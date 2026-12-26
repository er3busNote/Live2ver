package com.live2ver.web.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.livekit")
public class LiveKitProperties {
    private String url = "http://127.0.0.1:7880";
    private String wsUrl = "ws://127.0.0.1:7880";
    private String apiKey = "devkey";
    private String apiSecret = "devsecret_must_be_at_least_32_characters_long";
    private boolean ingressMock = true;
    private long tokenTtlSeconds = 3600L;

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getWsUrl() { return wsUrl; }
    public void setWsUrl(String wsUrl) { this.wsUrl = wsUrl; }
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getApiSecret() { return apiSecret; }
    public void setApiSecret(String apiSecret) { this.apiSecret = apiSecret; }
    public boolean isIngressMock() { return ingressMock; }
    public void setIngressMock(boolean ingressMock) { this.ingressMock = ingressMock; }
    public long getTokenTtlSeconds() { return tokenTtlSeconds; }
    public void setTokenTtlSeconds(long tokenTtlSeconds) { this.tokenTtlSeconds = tokenTtlSeconds; }
}
