package com.splitsmart.api.repository;

import com.splitsmart.api.entity.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {

    List<Settlement> findByGroupIdOrderBySettledAtDesc(Long groupId);

    List<Settlement> findByGroupIdIn(List<Long> groupIds);

    List<Settlement> findByFromUserIdOrToUserId(Long fromUserId, Long toUserId);

    List<Settlement> findBySettledAtBetween(Instant start, Instant end);
}
