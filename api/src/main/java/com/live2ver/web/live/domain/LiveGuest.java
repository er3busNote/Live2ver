package com.live2ver.web.live.domain;

import com.live2ver.web.live.enums.GuestStatus;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "LIVE_GUEST")
public class LiveGuest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "GUEST_ID")
    private Long guestId;

    @Column(name = "SESSION_ID", nullable = false)
    private Long sessionId;

    @Column(name = "MEMBER_ID", nullable = false)
    private Long memberId;

    @Column(name = "SEAT_NO", nullable = false)
    private int seatNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "GUEST_STATUS", nullable = false, length = 20)
    private GuestStatus guestStatus;

    @Column(name = "INVITED_AT")
    private Instant invitedAt;

    @Column(name = "JOINED_AT")
    private Instant joinedAt;

    @Column(name = "LEFT_AT")
    private Instant leftAt;

    protected LiveGuest() {}

    public LiveGuest(Long sessionId, Long memberId, int seatNo) {
        this.sessionId = sessionId;
        this.memberId = memberId;
        this.seatNo = seatNo;
        this.guestStatus = GuestStatus.INVITED;
        this.invitedAt = Instant.now();
    }

    public void accept() {
        this.guestStatus = GuestStatus.JOINED;
        this.joinedAt = Instant.now();
    }

    public void reject() {
        this.guestStatus = GuestStatus.REJECTED;
        this.leftAt = Instant.now();
    }

    public void leave() {
        this.guestStatus = GuestStatus.LEFT;
        this.leftAt = Instant.now();
    }

    public Long getGuestId() { return guestId; }
    public Long getSessionId() { return sessionId; }
    public Long getMemberId() { return memberId; }
    public int getSeatNo() { return seatNo; }
    public GuestStatus getGuestStatus() { return guestStatus; }
    public Instant getInvitedAt() { return invitedAt; }
    public Instant getJoinedAt() { return joinedAt; }
    public Instant getLeftAt() { return leftAt; }
}
