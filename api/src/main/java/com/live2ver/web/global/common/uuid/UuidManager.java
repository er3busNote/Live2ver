package com.live2ver.web.global.common.uuid;

import java.util.UUID;

public class UuidManager {
    private UuidManager() {}
    public static String generateId() { return UUID.randomUUID().toString().replace("-", "").toUpperCase(); }
    public static String generateUuid() { return UUID.randomUUID().toString(); }
}
