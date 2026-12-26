package room

import (
	"encoding/json"
	"sync"

	"github.com/live2ver/realtime-gateway/internal/connection"
	"github.com/live2ver/realtime-gateway/internal/event"
)

type RoomState struct {
	mu       sync.RWMutex
	clients  map[string]*connection.Client
	seenMsgs map[string]struct{}
	history  []event.Envelope
	seq      int64
	maxHist  int
}

func newRoomState(maxHist int) *RoomState {
	return &RoomState{
		clients:  make(map[string]*connection.Client),
		seenMsgs: make(map[string]struct{}),
		history:  make([]event.Envelope, 0, maxHist),
		maxHist:  maxHist,
	}
}

func (r *RoomState) nextSeq() int64 {
	r.seq++
	return r.seq
}

func (r *RoomState) appendHistory(env event.Envelope) {
	if len(r.history) >= r.maxHist {
		copy(r.history, r.history[1:])
		r.history[len(r.history)-1] = env
		return
	}
	r.history = append(r.history, env)
}

type Hub struct {
	mu      sync.RWMutex
	rooms   map[string]*RoomState
	maxHist int
}

func NewHub(maxHist int) *Hub {
	if maxHist <= 0 {
		maxHist = 200
	}
	return &Hub{
		rooms:   make(map[string]*RoomState),
		maxHist: maxHist,
	}
}

func (h *Hub) getOrCreate(roomID string) *RoomState {
	h.mu.Lock()
	defer h.mu.Unlock()
	r, ok := h.rooms[roomID]
	if !ok {
		r = newRoomState(h.maxHist)
		h.rooms[roomID] = r
	}
	return r
}

func (h *Hub) Join(roomID string, c *connection.Client) (int, int64) {
	r := h.getOrCreate(roomID)
	r.mu.Lock()
	r.clients[c.ConnectionID] = c
	count := len(r.clients)
	seq := r.nextSeq()
	r.mu.Unlock()
	c.SetRoom(roomID)
	return count, seq
}

func (h *Hub) Leave(roomID string, c *connection.Client) int {
	h.mu.RLock()
	r, ok := h.rooms[roomID]
	h.mu.RUnlock()
	if !ok {
		return 0
	}
	r.mu.Lock()
	delete(r.clients, c.ConnectionID)
	count := len(r.clients)
	r.mu.Unlock()
	c.SetRoom("")
	return count
}

func (h *Hub) RecordAndDuplicateCheck(roomID, clientMessageID string) bool {
	if clientMessageID == "" {
		return false
	}
	r := h.getOrCreate(roomID)
	r.mu.Lock()
	defer r.mu.Unlock()
	if _, exists := r.seenMsgs[clientMessageID]; exists {
		return true
	}
	if len(r.seenMsgs) > 5000 {
		clear(r.seenMsgs)
	}
	r.seenMsgs[clientMessageID] = struct{}{}
	return false
}

func (h *Hub) Broadcast(roomID string, env event.Envelope, recordHistory bool) int {
	h.mu.RLock()
	r, ok := h.rooms[roomID]
	h.mu.RUnlock()
	if !ok {
		return 0
	}
	r.mu.Lock()
	if env.Sequence == 0 {
		env.Sequence = r.nextSeq()
	}
	if recordHistory {
		r.appendHistory(env)
	}
	targets := make([]*connection.Client, 0, len(r.clients))
	for _, c := range r.clients {
		targets = append(targets, c)
	}
	r.mu.Unlock()

	data, err := json.Marshal(env)
	if err != nil {
		return 0
	}
	delivered := 0
	for _, c := range targets {
		select {
		case c.Send <- data:
			delivered++
		default:
		}
	}
	return delivered
}

// ReplaySince supports reconnect recovery from last received sequence number.
func (h *Hub) ReplaySince(roomID string, lastSeq int64) []event.Envelope {
	h.mu.RLock()
	r, ok := h.rooms[roomID]
	h.mu.RUnlock()
	if !ok || lastSeq <= 0 {
		return nil
	}
	r.mu.RLock()
	defer r.mu.RUnlock()
	out := make([]event.Envelope, 0)
	for _, env := range r.history {
		if env.Sequence > lastSeq {
			out = append(out, env)
		}
	}
	return out
}
