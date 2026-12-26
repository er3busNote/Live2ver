package connection

import (
	"encoding/json"
	"sync"
	"time"

	"github.com/google/uuid"
	"github.com/gorilla/websocket"
	"github.com/live2ver/realtime-gateway/internal/event"
	"github.com/live2ver/realtime-gateway/internal/rate_limit"
)

const (
	writeWait = 10 * time.Second
	pongWait  = 60 * time.Second
)

// Client separates ConnectionID from MemberID to support multi-device connections.
type Client struct {
	ConnectionID string
	MemberID     string
	MemberUUID   string
	Nickname     string
	RoomID       string
	Conn         *websocket.Conn
	Send         chan []byte
	Limiter      *rate_limit.Limiter
	mu           sync.RWMutex
	authed       bool
}

func NewClient(conn *websocket.Conn, rateLimitPerSec int) *Client {
	return &Client{
		ConnectionID: uuid.NewString(),
		Conn:         conn,
		Send:         make(chan []byte, 256),
		Limiter:      rate_limit.NewLimiter(rateLimitPerSec),
	}
}

func (c *Client) SetAuthenticated(memberID, memberUUID, nickname string) {
	c.mu.Lock()
	defer c.mu.Unlock()
	c.MemberID = memberID
	c.MemberUUID = memberUUID
	c.Nickname = nickname
	c.authed = true
}

func (c *Client) IsAuthenticated() bool {
	c.mu.RLock()
	defer c.mu.RUnlock()
	return c.authed
}

func (c *Client) SetRoom(roomID string) {
	c.mu.Lock()
	defer c.mu.Unlock()
	c.RoomID = roomID
}

func (c *Client) CurrentRoom() string {
	c.mu.RLock()
	defer c.mu.RUnlock()
	return c.RoomID
}

func (c *Client) SendEnvelope(env event.Envelope) bool {
	data, err := json.Marshal(env)
	if err != nil {
		return false
	}
	select {
	case c.Send <- data:
		return true
	default:
		return false
	}
}

func (c *Client) WritePump() {
	ticker := time.NewTicker(30 * time.Second)
	defer func() {
		ticker.Stop()
		_ = c.Conn.Close()
	}()
	for {
		select {
		case message, ok := <-c.Send:
			_ = c.Conn.SetWriteDeadline(time.Now().Add(writeWait))
			if !ok {
				_ = c.Conn.WriteMessage(websocket.CloseMessage, []byte{})
				return
			}
			if err := c.Conn.WriteMessage(websocket.TextMessage, message); err != nil {
				return
			}
		case <-ticker.C:
			_ = c.Conn.SetWriteDeadline(time.Now().Add(writeWait))
			if err := c.Conn.WriteMessage(websocket.PingMessage, nil); err != nil {
				return
			}
		}
	}
}
