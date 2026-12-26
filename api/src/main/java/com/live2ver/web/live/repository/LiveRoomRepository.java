package com.live2ver.web.live.repository;

import com.live2ver.web.live.domain.LiveRoom;
import com.live2ver.web.live.enums.RoomStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LiveRoomRepository extends JpaRepository<LiveRoom, Long> {
    Optional<LiveRoom> findByRoomUuid(String roomUuid);
    List<LiveRoom> findByRoomStatusOrderByUpdatedAtDesc(RoomStatus status);
    List<LiveRoom> findByRoomStatusAndCategoryIdOrderByUpdatedAtDesc(RoomStatus status, Long categoryId);
    List<LiveRoom> findAllByOrderByCreatedAtDesc();
}
