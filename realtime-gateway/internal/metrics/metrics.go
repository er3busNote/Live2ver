package metrics

import (
	"fmt"
	"net/http"
	"sync/atomic"
)

type Registry struct {
	ActiveConnections atomic.Int64
	MessagesReceived  atomic.Int64
	MessagesBroadcast atomic.Int64
	RateLimited       atomic.Int64
	AuthFailures      atomic.Int64
}

func (r *Registry) ServeHTTP(w http.ResponseWriter, _ *http.Request) {
	w.Header().Set("Content-Type", "text/plain; version=0.0.4")
	fmt.Fprintf(w,
		"gateway_active_connections %d\n"+
			"gateway_messages_received_total %d\n"+
			"gateway_messages_broadcast_total %d\n"+
			"gateway_rate_limited_total %d\n"+
			"gateway_auth_failures_total %d\n",
		r.ActiveConnections.Load(),
		r.MessagesReceived.Load(),
		r.MessagesBroadcast.Load(),
		r.RateLimited.Load(),
		r.AuthFailures.Load(),
	)
}
