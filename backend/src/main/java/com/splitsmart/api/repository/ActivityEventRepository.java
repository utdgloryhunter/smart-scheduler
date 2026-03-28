package com.splitsmart.api.repository;

import com.splitsmart.api.entity.ActivityEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityEventRepository extends JpaRepository<ActivityEvent, Long> {

    List<ActivityEvent> findTop20ByActorIdOrderByCreatedAtDesc(Long actorId);

    List<ActivityEvent> findTop20ByGroupIdOrderByCreatedAtDesc(Long groupId);

    List<ActivityEvent> findTop30ByGroupIdInOrderByCreatedAtDesc(List<Long> groupIds);
}
