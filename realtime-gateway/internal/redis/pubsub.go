package redis

import (
	"context"
	"encoding/json"
	"log"
	"time"

	"github.com/live2ver/realtime-gateway/internal/event"
	goredis "github.com/redis/go-redis/v9"
)

const BroadcastChannel = "live2ver:room:events"

type Client struct {
	rdb *goredis.Client
}

func NewClient(addr, password string) *Client {
	if addr == "" {
		return &Client{}
	}
	rdb := goredis.NewClient(&goredis.Options{
		Addr:     addr,
		Password: password,
	})
	ctx, cancel := context.WithTimeout(context.Background(), 2*time.Second)
	defer cancel()
	if err := rdb.Ping(ctx).Err(); err != nil {
		log.Printf("redis unavailable (%v); continuing in single-node mode", err)
		_ = rdb.Close()
		return &Client{}
	}
	log.Printf("connected to redis at %s", addr)
	return &Client{rdb: rdb}
}

func (c *Client) Publish(ctx context.Context, env event.Envelope) {
	if c.rdb == nil {
		return
	}
	data, err := json.Marshal(env)
	if err != nil {
		return
	}
	if err := c.rdb.Publish(ctx, BroadcastChannel, data).Err(); err != nil {
		log.Printf("redis publish failed: %v", err)
	}
}

func (c *Client) Subscribe(ctx context.Context, onEvent func(event.Envelope)) {
	if c.rdb == nil {
		return
	}
	sub := c.rdb.Subscribe(ctx, BroadcastChannel)
	ch := sub.Channel()
	go func() {
		defer func() { _ = sub.Close() }()
		for {
			select {
			case <-ctx.Done():
				return
			case msg, ok := <-ch:
				if !ok {
					return
				}
				var env event.Envelope
				if err := json.Unmarshal([]byte(msg.Payload), &env); err == nil {
					onEvent(env)
				}
			}
		}
	}()
}

func (c *Client) SetPresence(ctx context.Context, memberID, connID, roomID string) {
	if c.rdb == nil {
		return
	}
	key := "presence:member:" + memberID
	_ = c.rdb.HSet(ctx, key, connID, roomID).Err()
	_ = c.rdb.Expire(ctx, key, 2*time.Minute).Err()
}

func (c *Client) ClearPresence(ctx context.Context, memberID, connID string) {
	if c.rdb == nil {
		return
	}
	_ = c.rdb.HDel(ctx, "presence:member:"+memberID, connID).Err()
}
