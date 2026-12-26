package main

import (
	"context"
	"log"
	"net/http"
	"os"
	"os/signal"
	"syscall"
	"time"

	"github.com/live2ver/realtime-gateway/internal/authentication"
	"github.com/live2ver/realtime-gateway/internal/config"
	"github.com/live2ver/realtime-gateway/internal/event"
	"github.com/live2ver/realtime-gateway/internal/metrics"
	"github.com/live2ver/realtime-gateway/internal/rabbitmq"
	"github.com/live2ver/realtime-gateway/internal/redis"
	"github.com/live2ver/realtime-gateway/internal/room"
	"github.com/live2ver/realtime-gateway/internal/server"
)

func main() {
	cfg := config.Load()
	ctx, cancel := context.WithCancel(context.Background())
	defer cancel()

	hub := room.NewHub(cfg.MaxHistorySize)
	verifier := authentication.NewVerifier(cfg.JWTSecret)
	rdb := redis.NewClient(cfg.RedisAddr, cfg.RedisPassword)
	reg := &metrics.Registry{}

	// Multi-node fanout via Redis Pub/Sub
	rdb.Subscribe(ctx, func(env event.Envelope) {
		if env.RoomID != "" {
			delivered := hub.Broadcast(env.RoomID, env, false)
			reg.MessagesBroadcast.Add(int64(delivered))
		}
	})

	// Transactional Outbox events from Spring Boot via RabbitMQ
	rabbitmq.StartConsumer(ctx, cfg.RabbitMQURL, cfg.RabbitMQExch, cfg.RabbitMQQueue, func(env event.Envelope) {
		if env.RoomID != "" {
			delivered := hub.Broadcast(env.RoomID, env, env.EventType == event.TypeChatMessage)
			reg.MessagesBroadcast.Add(int64(delivered))
		}
	})

	srv := server.New(cfg, hub, verifier, rdb, reg)
	httpServer := &http.Server{
		Addr:    ":" + cfg.Port,
		Handler: srv.Routes(),
	}

	go func() {
		log.Printf("live2ver realtime-gateway listening on :%s", cfg.Port)
		if err := httpServer.ListenAndServe(); err != nil && err != http.ErrServerClosed {
			log.Fatalf("server error: %v", err)
		}
	}()

	quit := make(chan os.Signal, 1)
	signal.Notify(quit, syscall.SIGINT, syscall.SIGTERM)
	<-quit
	cancel()

	shutdownCtx, shutdownCancel := context.WithTimeout(context.Background(), 5*time.Second)
	defer shutdownCancel()
	_ = httpServer.Shutdown(shutdownCtx)
}
