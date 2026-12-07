package com.sportpark.group;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {

    long countByGroupIdAndStatus(Long groupId, MembershipStatus status);

    Optional<GroupMember> findByGroupIdAndUserId(Long groupId, Long userId);

    /** "Nhóm bạn đã tham gia". */
    List<GroupMember> findByUserIdAndStatus(Long userId, MembershipStatus status);

    List<GroupMember> findByGroupIdAndStatusOrderByCreatedAtAsc(Long groupId, MembershipStatus status);
}
