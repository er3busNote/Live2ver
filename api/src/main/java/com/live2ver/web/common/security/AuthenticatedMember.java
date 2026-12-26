package com.live2ver.web.common.security;

import java.util.List;

public record AuthenticatedMember(
    Long memberId,
    String memberUuid,
    String nickname,
    List<String> roles
) {
    public boolean hasRole(String roleCode) {
        return roles != null && roles.contains(roleCode);
    }
}
