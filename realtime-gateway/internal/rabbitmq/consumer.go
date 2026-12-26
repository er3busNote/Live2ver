package rabbitmq

import (
	"context"
	"encoding/json"
	"log"

	"github.com/live2ver/realtime-gateway/internal/event"
	amqp "github.com/rabbitmq/amqp091-go"
)

type outboxEnvelope struct {
	EventID       string `json:"eventId"`
	EventType     string `json:"eventType"`
	AggregateType string `json:"aggregateType"`
	AggregateID   string `json:"aggregateId"`
	Timestamp     string `json:"timestamp"`
	Payload       string `json:"payload"`
}

func StartConsumer(ctx context.Context, url, exchange, queueName string, onEvent func(event.Envelope)) {
	if url == "" {
		log.Println("rabbitmq URL not configured; skipping outbox consumer")
		return
	}
	go func() {
		conn, err := amqp.Dial(url)
		if err != nil {
			log.Printf("rabbitmq connect failed (%v); skipping outbox consumer", err)
			return
		}
		defer func() { _ = conn.Close() }()

		ch, err := conn.Channel()
		if err != nil {
			log.Printf("rabbitmq channel failed: %v", err)
			return
		}
		defer func() { _ = ch.Close() }()

		_ = ch.ExchangeDeclare(exchange, "topic", true, false, false, false, nil)
		q, err := ch.QueueDeclare(queueName, true, false, false, false, nil)
		if err != nil {
			log.Printf("rabbitmq queue declare failed: %v", err)
			return
		}
		for _, pattern := range []string{"live.*", "chat.*", "gift.*"} {
			_ = ch.QueueBind(q.Name, pattern, exchange, false, nil)
		}

		msgs, err := ch.Consume(q.Name, "live2ver-gateway", true, false, false, false, nil)
		if err != nil {
			log.Printf("rabbitmq consume failed: %v", err)
			return
		}
		log.Printf("rabbitmq consumer started on queue=%s", queueName)

		for {
			select {
			case <-ctx.Done():
				return
			case d, ok := <-msgs:
				if !ok {
					return
				}
				var raw outboxEnvelope
				if err := json.Unmarshal(d.Body, &raw); err != nil {
					continue
				}
				env := event.Envelope{
					EventID:   raw.EventID,
					EventType: raw.EventType,
					RoomID:    raw.AggregateID,
					Timestamp: raw.Timestamp,
					Payload:   json.RawMessage(raw.Payload),
				}
				onEvent(env)
			}
		}
	}()
}
