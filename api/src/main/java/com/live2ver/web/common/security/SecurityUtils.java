package com.live2ver.web.common.security;

import com.live2ver.web.common.exception.BusinessException;
import com.live2ver.web.common.exception.ErrorCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {
    private SecurityUtils() {}

    public static AuthenticatedMember getCurrentMember() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedMember member)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return member;
    }

    public static Long getCurrentMemberId() {
        return getCurrentMember().memberId();
    }

    public static boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedMember member)) {
            return false;
        }
        return member.hasRole("ADMIN");
    }
}
