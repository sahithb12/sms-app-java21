package com.example.smsapp.repository;

import com.example.smsapp.entity.GroupMembership;
import com.example.smsapp.entity.UserAccount;
import com.example.smsapp.entity.UserGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupMembershipRepository extends JpaRepository<GroupMembership, Long> {
    List<GroupMembership> findByGroup(UserGroup group);
    List<GroupMembership> findByUser(UserAccount user);
    Optional<GroupMembership> findByUserAndGroup(UserAccount user, UserGroup group);
    boolean existsByUserAndGroup(UserAccount user, UserGroup group);
}
