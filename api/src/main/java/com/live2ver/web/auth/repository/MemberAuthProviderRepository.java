package com.live2ver.web.auth.repository;

import com.live2ver.web.auth.domain.MemberAuthProvider;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberAuthProviderRepository extends JpaRepository<MemberAuthProvider, Long> {
    Optional<MemberAuthProvider> findByProviderAndProviderUserId(String provider, String providerUserId);
}
