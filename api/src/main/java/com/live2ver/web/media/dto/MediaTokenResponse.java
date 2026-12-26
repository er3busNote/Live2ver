package com.live2ver.web.media.dto;

public record MediaTokenResponse(
    String serverUrl,
    String roomName,
    String identity,
    String token,
    boolean canPublish,
    boolean canSubscribe,
    long ttlSeconds
) {}
