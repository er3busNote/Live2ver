package server

import (
	"context"
	"encoding/json"
	"log"
	"net/http"

	"github.com/gorilla/websocket"
	"github.com/live2ver/realtime-gateway/internal/authentication"
	"github.com/live2ver/realtime-gateway/internal/config"
	"github.com/live2ver/realtime-gateway/internal/connection"
	"github.com/live2ver/realtime-gateway/internal/event"
	"github.com/live2ver/realtime-gateway/internal/metrics"
	"github.com/live2ver/realtime-gateway/internal/redis"
	"github.com/live2ver/realtime-gateway/internal/room"
)

type Server struct {
	cfg      config.Config
	hub      *room.Hub
	verifier *authentication.Verifier
	redis    *redis.Client
	metrics  *metrics.Registry
	upgrader websocket.Upgrader
}

func New(cfg config.Config, hub *room.Hub, verifier *authentication.Verifier, rdb *redis.Client, reg *metrics.Registry) *Server {
	return &Server{
		cfg:      cfg,
		hub:      hub,
		verifier: verifier,
		redis:    rdb,
		metrics:  reg,
		upgrader: websocket.Upgrader{
			CheckOrigin: func(_ *http.Request) bool { return true },
		},
	}
}

func (s *Server) Routes() http.Handler {
	mux := http.NewServeMux()
	mux.HandleFunc("/healthz", func(w http.ResponseWriter, _ *http.Request) {
		w.Header().Set("Content-Type", "application/json")
		_, _ = w.Write([]byte(`{"status":"UP"}`))
	})
	mux.Handle("/metrics", s.metrics)
	mux.HandleFunc("/ws/v1", s.handleWS)
	return mux
}

func (s *Server) handleWS(w http.ResponseWriter, r *http.Request) {
	conn, err := s.upgrader.Upgrade(w, r, nil)
	if err != nil {
		log.Printf("ws upgrade failed: %v", err)
		return
	}
	client := connection.NewClient(conn, s.cfg.RateLimitPerSec)
	s.metrics.ActiveConnections.Add(1)
	defer func() {
		s.cleanupClient(client)
		close(client.Send)
		s.metrics.ActiveConnections.Add(-1)
	}()

	go client.WritePump()

	for {
		_, data, err := conn.ReadMessage()
		if err != nil {
			break
		}
		s.metrics.MessagesReceived.Add(1)
		if !client.Limiter.Allow() {
			s.metrics.RateLimited.Add(1)
			client.SendEnvelope(event.New(event.TypeError, client.CurrentRoom(), "", 0, map[string]string{
				"code":    "RATE_LIMITED",
				"message": "too many messages",
			}))
			continue
		}
		var env event.Envelope
		if err := json.Unmarshal(data, &env); err != nil {
			client.SendEnvelope(event.New(event.TypeError, "", "", 0, map[string]string{
				"code":    "INVALID_FORMAT",
				"message": "invalid JSON envelope",
			}))
			continue
		}
		s.dispatch(r.Context(), client, env)
	}
}

func (s *Server) dispatch(ctx context.Context, client *connection.Client, env event.Envelope) {
	switch env.EventType {
	case event.TypePing:
		client.SendEnvelope(event.New(event.TypePong, client.CurrentRoom(), "", 0, nil))
	case event.TypeAuth:
		// Authenticate via initial WebSocket frame (avoids leaking JWT in URL query strings).
		var payload struct {
			Token string `json:"token"`
		}
		if err := json.Unmarshal(env.Payload, &payload); err != nil {
			s.metrics.AuthFailures.Add(1)
			client.SendEnvelope(event.New(event.TypeError, "", "", 0, map[string]string{"code": "AUTH_FAILED"}))
			return
		}
		principal, err := s.verifier.VerifyAccessToken(payload.Token)
		if err != nil {
			s.metrics.AuthFailures.Add(1)
			client.SendEnvelope(event.New(event.TypeError, "", "", 0, map[string]string{"code": "INVALID_TOKEN"}))
			return
		}
		client.SetAuthenticated(principal.MemberID, principal.MemberUUID, principal.Nickname)
		s.redis.SetPresence(ctx, principal.MemberID, client.ConnectionID, "")
		client.SendEnvelope(event.New(event.TypeAuthOK, "", principal.MemberID, 0, map[string]string{
			"connectionId": client.ConnectionID,
			"memberId":     principal.MemberID,
			"nickname":     principal.Nickname,
		}))
	case event.TypeRoomJoin:
		if !client.IsAuthenticated() {
			client.SendEnvelope(event.New(event.TypeError, env.RoomID, "", 0, map[string]string{"code": "UNAUTHORIZED"}))
			return
		}
		var payload struct {
			LastSequence int64 `json:"lastSequence"`
		}
		_ = json.Unmarshal(env.Payload, &payload)
		if prev := client.CurrentRoom(); prev != "" && prev != env.RoomID {
			s.hub.Leave(prev, client)
		}
		count, seq := s.hub.Join(env.RoomID, client)
		s.redis.SetPresence(ctx, client.MemberID, client.ConnectionID, env.RoomID)
		client.SendEnvelope(event.New(event.TypeRoomJoined, env.RoomID, client.MemberID, seq, map[string]any{
			"viewerCount": count,
		}))
		for _, missed := range s.hub.ReplaySince(env.RoomID, payload.LastSequence) {
			client.SendEnvelope(missed)
		}
		s.broadcastRoom(ctx, env.RoomID, event.New(event.TypeViewerCount, env.RoomID, "", 0, map[string]any{
			"viewerCount": count,
		}), false)
	case event.TypeRoomLeave:
		if !client.IsAuthenticated() {
			return
		}
		roomID := env.RoomID
		if roomID == "" {
			roomID = client.CurrentRoom()
		}
		count := s.hub.Leave(roomID, client)
		client.SendEnvelope(event.New(event.TypeRoomLeft, roomID, client.MemberID, 0, nil))
		s.broadcastRoom(ctx, roomID, event.New(event.TypeViewerCount, roomID, "", 0, map[string]any{
			"viewerCount": count,
		}), false)
	case event.TypeChatSend:
		if !client.IsAuthenticated() {
			client.SendEnvelope(event.New(event.TypeError, env.RoomID, "", 0, map[string]string{"code": "UNAUTHORIZED"}))
			return
		}
		var payload struct {
			ClientMessageID string `json:"clientMessageId"`
			MessageType     string `json:"messageType"`
			Content         string `json:"content"`
		}
		if err := json.Unmarshal(env.Payload, &payload); err != nil || payload.Content == "" {
			client.SendEnvelope(event.New(event.TypeError, env.RoomID, "", 0, map[string]string{"code": "INVALID_CHAT"}))
			return
		}
		roomID := env.RoomID
		if roomID == "" {
			roomID = client.CurrentRoom()
		}
		if s.hub.RecordAndDuplicateCheck(roomID, payload.ClientMessageID) {
			return
		}
		out := event.New(event.TypeChatMessage, roomID, client.MemberID, 0, map[string]string{
			"clientMessageId": payload.ClientMessageID,
			"nickname":        client.Nickname,
			"messageType":     payload.MessageType,
			"content":         payload.Content,
		})
		s.broadcastRoom(ctx, roomID, out, true)
	}
}

func (s *Server) broadcastRoom(ctx context.Context, roomID string, env event.Envelope, recordHistory bool) {
	delivered := s.hub.Broadcast(roomID, env, recordHistory)
	s.metrics.MessagesBroadcast.Add(int64(delivered))
	s.redis.Publish(ctx, env)
}

func (s *Server) cleanupClient(client *connection.Client) {
	if roomID := client.CurrentRoom(); roomID != "" {
		count := s.hub.Leave(roomID, client)
		s.hub.Broadcast(roomID, event.New(event.TypeViewerCount, roomID, "", 0, map[string]any{
			"viewerCount": count,
		}), false)
	}
	if client.MemberID != "" {
		s.redis.ClearPresence(context.Background(), client.MemberID, client.ConnectionID)
	}
}
