package com.live2ver.web;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.live2ver.web.common.event.OutboxEventRepository;
import com.live2ver.web.member.enums.RoleCode;
import com.live2ver.web.member.service.MemberService;
import com.live2ver.web.payment.service.PaymentService;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PlatformIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired MemberService memberService;
    @Autowired OutboxEventRepository outboxEventRepository;
    @Autowired PaymentService paymentService;

    private JsonNode signupAndGetData(String email, String nickname) throws Exception {
        String body = mockMvc.perform(post("/api/v1/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "email", email,
                    "password", "password123!",
                    "nickname", nickname
                ))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.code").value("CREATED"))
            .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("data");
    }

    @Test
    @DisplayName("인증: 회원가입 -> 로그인 -> Refresh Token Rotation 검증")
    void authLifecycleAndRotation() throws Exception {
        JsonNode signup = signupAndGetData("auth1@test.com", "AuthUser1");
        String oldRefresh = signup.get("refreshToken").asText();

        String refreshedBody = mockMvc.perform(post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("refreshToken", oldRefresh))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andReturn().getResponse().getContentAsString();
        String newRefresh = objectMapper.readTree(refreshedBody).get("data").get("refreshToken").asText();
        assertNotEquals(oldRefresh, newRefresh);

        // Old refresh token must be rejected after rotation
        mockMvc.perform(post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("refreshToken", oldRefresh))))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("라이브·미디어·채팅·선물·정산·Outbox·관리자 End-to-End 정합성 검증")
    void endToEndPlatformFlow() throws Exception {
        JsonNode hostData = signupAndGetData("host@test.com", "StreamerHost");
        JsonNode viewerData = signupAndGetData("viewer@test.com", "ViewerOne");
        String hostToken = hostData.get("accessToken").asText();
        String viewerToken = viewerData.get("accessToken").asText();
        long hostId = hostData.get("memberId").asLong();

        // 1. Create & start live room
        String createRoomBody = mockMvc.perform(post("/api/v1/live/rooms")
                .header("Authorization", "Bearer " + hostToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "title", "첫 번째 라이브 방송",
                    "categoryId", 1,
                    "visibility", "PUBLIC"
                ))))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        long roomId = objectMapper.readTree(createRoomBody).get("data").get("roomId").asLong();

        String startBody = mockMvc.perform(post("/api/v1/live/rooms/" + roomId + "/start")
                .header("Authorization", "Bearer " + hostToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.roomStatus").value("LIVE"))
            .andReturn().getResponse().getContentAsString();
        long sessionId = objectMapper.readTree(startBody).get("data").get("activeSessionId").asLong();

        // 2. LiveKit token permissions: Host canPublish=true, Viewer canPublish=false
        mockMvc.perform(post("/api/v1/media/live/" + sessionId + "/token")
                .header("Authorization", "Bearer " + hostToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.canPublish").value(true));

        mockMvc.perform(post("/api/v1/media/live/" + sessionId + "/token")
                .header("Authorization", "Bearer " + viewerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.canPublish").value(false));

        // 3. Payment order & idempotent confirmation (productId=2 -> 500 + 25 = 525 coins)
        String orderBody = mockMvc.perform(post("/api/v1/payments/orders")
                .header("Authorization", "Bearer " + viewerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("productId", 2, "provider", "TOSS"))))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        String orderUuid = objectMapper.readTree(orderBody).get("data").get("orderUuid").asText();

        mockMvc.perform(post("/api/v1/payments/confirm")
                .header("Authorization", "Bearer " + viewerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "orderUuid", orderUuid,
                    "providerTransactionId", "tx-001"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.paymentStatus").value("APPROVED"));

        // Duplicate confirm must be idempotent
        mockMvc.perform(post("/api/v1/payments/confirm")
                .header("Authorization", "Bearer " + viewerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "orderUuid", orderUuid,
                    "providerTransactionId", "tx-001"
                ))))
            .andExpect(status().isOk());

        // Wallet should contain exactly 525 coins
        mockMvc.perform(get("/api/v1/wallet")
                .header("Authorization", "Bearer " + viewerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[0].balance").value(525));

        // Webhook HMAC signature check
        String webhookPayload = "{\"event\":\"PAYMENT_SUCCEEDED\"}";
        mockMvc.perform(post("/api/v1/payments/webhooks/toss")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Signature", paymentService.computeSignature(webhookPayload))
                .content(webhookPayload))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/payments/webhooks/toss")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Signature", "invalid-sig")
                .content(webhookPayload))
            .andExpect(status().isUnauthorized());

        // 4. Send gift idempotently (giftId=3 -> 50 coins * 2 = 100 coins)
        String giftJson = objectMapper.writeValueAsString(Map.of(
            "sessionId", sessionId,
            "receiverId", hostId,
            "giftId", 3,
            "quantity", 2
        ));
        mockMvc.perform(post("/api/v1/gifts/send")
                .header("Authorization", "Bearer " + viewerToken)
                .header("Idempotency-Key", "idem-gift-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(giftJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.totalAmount").value(100));

        // Duplicate gift send must NOT double-charge
        mockMvc.perform(post("/api/v1/gifts/send")
                .header("Authorization", "Bearer " + viewerToken)
                .header("Idempotency-Key", "idem-gift-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(giftJson))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/wallet")
                .header("Authorization", "Bearer " + viewerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[0].balance").value(425));

        // Creator dashboard: 100 gross * (1 - 0.30) = 70 net withdrawable
        mockMvc.perform(get("/api/v1/creators/me/dashboard")
                .header("Authorization", "Bearer " + hostToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.withdrawableBalance").value(70));

        // 5. Settlement hold -> reject -> released back
        String settleBody = mockMvc.perform(post("/api/v1/creators/me/settlements")
                .header("Authorization", "Bearer " + hostToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "amount", 50,
                    "bankAccountInfo", "KB 123-456-7890"
                ))))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        long settlementId = objectMapper.readTree(settleBody).get("data").get("settlementId").asLong();

        mockMvc.perform(get("/api/v1/creators/me/dashboard")
                .header("Authorization", "Bearer " + hostToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.withdrawableBalance").value(20))
            .andExpect(jsonPath("$.data.reservedBalance").value(50));

        // Non-admin rejected from admin endpoint
        mockMvc.perform(get("/api/v1/admin/settlements")
                .header("Authorization", "Bearer " + hostToken))
            .andExpect(status().isForbidden());

        // Grant ADMIN role and reject settlement -> balance restored to 70
        JsonNode adminData = signupAndGetData("admin@test.com", "PlatformAdmin");
        memberService.grantRole(adminData.get("memberId").asLong(), RoleCode.ADMIN);
        String adminLogin = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "email", "admin@test.com",
                    "password", "password123!"
                ))))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        String adminToken = objectMapper.readTree(adminLogin).get("data").get("accessToken").asText();

        mockMvc.perform(post("/api/v1/admin/settlements/" + settlementId + "/reject")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("note", "계좌 확인 필요"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.settlementStatus").value("REJECTED"));

        mockMvc.perform(get("/api/v1/creators/me/dashboard")
                .header("Authorization", "Bearer " + hostToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.withdrawableBalance").value(70))
            .andExpect(jsonPath("$.data.reservedBalance").value(0));

        // Verify Outbox events were recorded inside DB transactions
        assertTrue(outboxEventRepository.count() >= 5, "Expected outbox events to be persisted");
    }
}
