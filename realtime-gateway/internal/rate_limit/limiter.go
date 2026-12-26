package rate_limit

import (
	"sync"
	"time"
)

type Limiter struct {
	mu       sync.Mutex
	maxRate  int
	tokens   int
	lastTick time.Time
}

func NewLimiter(maxPerSec int) *Limiter {
	if maxPerSec <= 0 {
		maxPerSec = 10
	}
	return &Limiter{
		maxRate:  maxPerSec,
		tokens:   maxPerSec,
		lastTick: time.Now(),
	}
}

func (l *Limiter) Allow() bool {
	l.mu.Lock()
	defer l.mu.Unlock()
	now := time.Now()
	if now.Sub(l.lastTick) >= time.Second {
		l.tokens = l.maxRate
		l.lastTick = now
	}
	if l.tokens <= 0 {
		return false
	}
	l.tokens--
	return true
}
