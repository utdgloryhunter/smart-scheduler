package com.splitsmart.api.repository;

import com.splitsmart.api.entity.ExpenseGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExpenseGroupRepository extends JpaRepository<ExpenseGroup, Long> {

    Optional<ExpenseGroup> findByInviteCode(String inviteCode);

    boolean existsByInviteCode(String inviteCode);
}
