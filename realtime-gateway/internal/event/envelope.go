package event

import (
	"encoding/json"
	"time"

	"github.com/google/uuid"
)

// Envelope matches docs/ARCHITECTURE_DESIGN.md section 6.2.
type Envelope struct {
	EventID   string          `json:"eventId"`
	EventType string          `json:"eventType"`
	RoomID    string          `json:"roomId,omitempty"`
	SenderID  string          `json:"senderId,omitempty"`
	Sequence  int64           `json:"sequence,omitempty"`
	Timestamp string          `json:"timestamp"`
	Payload   json.RawMessage `json:"payload,omitempty"`
}

func New(eventType, roomID, senderID string, sequence int64, payload any) Envelope {
	var raw json.RawMessage
	if payload != nil {
		if b, err := json.Marshal(payload); err == nil {
			raw = b
		}
	}
	return Envelope{
		EventID:   uuid.NewString(),
		EventType: eventType,
		RoomID:    roomID,
		SenderID:  senderID,
		Sequence:  sequence,
		Timestamp: time.Now().UTC().Format(time.RFC3339Nano),
		Payload:   raw,
	}
}

const (
	TypeAuth         = "AUTH"
	TypeAuthOK       = "AUTH_OK"
	TypeError        = "ERROR"
	TypePing         = "PING"
	TypePong         = "PONG"
	TypeRoomJoin     = "ROOM_JOIN"
	TypeRoomJoined   = "ROOM_JOINED"
	TypeRoomLeave    = "ROOM_LEAVE"
	TypeRoomLeft     = "ROOM_LEFT"
	TypeUserJoined   = "USER_JOINED"
	TypeUserLeft     = "USER_LEFT"
	TypeViewerCount  = "VIEWER_COUNT"
	TypeChatSend     = "CHAT_SEND"
	TypeChatMessage  = "CHAT_MESSAGE"
	TypeChatDelete   = "CHAT_DELETE"
	TypeChatBanned   = "CHAT_BANNED"
	TypeChatUnbanned = "CHAT_UNBANNED"
	TypeGiftReceived = "GIFT_RECEIVED"
	TypeLiveStarted  = "LIVE_STARTED"
	TypeLiveEnded    = "LIVE_ENDED"
)
