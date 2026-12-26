package config

import (
	"os"
	"strconv"
)

type Config struct {
	Port            string
	JWTSecret       string
	RedisAddr       string
	RedisPassword   string
	RabbitMQURL     string
	RabbitMQQueue   string
	RabbitMQExch    string
	RateLimitPerSec int
	MaxHistorySize  int
}

func Load() Config {
	return Config{
		Port:            env("PORT", "8081"),
		JWTSecret:       env("JWT_SECRET", "live2ver-web-jwttoken-startapp!@2026-secret"),
		RedisAddr:       env("REDIS_ADDR", "127.0.0.1:6379"),
		RedisPassword:   env("REDIS_PASSWORD", ""),
		RabbitMQURL:     env("RABBITMQ_URL", ""),
		RabbitMQQueue:   env("RABBITMQ_QUEUE", "live2ver.realtime.gateway"),
		RabbitMQExch:    env("RABBITMQ_EXCHANGE", "live2ver.events"),
		RateLimitPerSec: envInt("RATE_LIMIT_PER_SEC", 10),
		MaxHistorySize:  envInt("MAX_HISTORY_SIZE", 200),
	}
}

func env(key, fallback string) string {
	if v := os.Getenv(key); v != "" {
		return v
	}
	return fallback
}

func envInt(key string, fallback int) int {
	if v := os.Getenv(key); v != "" {
		if n, err := strconv.Atoi(v); err == nil {
			return n
		}
	}
	return fallback
}
