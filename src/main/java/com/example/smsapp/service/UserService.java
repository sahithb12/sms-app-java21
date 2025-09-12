package com.example.smsapp.service;

import com.example.smsapp.dto.UserRegistrationRequest;
import com.example.smsapp.entity.GroupMembership;
import com.example.smsapp.entity.UserAccount;
import com.example.smsapp.entity.UserGroup;
import com.example.smsapp.repository.GroupMembershipRepository;
import com.example.smsapp.repository.UserAccountRepository;
import com.example.smsapp.repository.UserGroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {
    private final UserAccountRepository userRepository;
    private final UserGroupRepository groupRepository;
    private final GroupMembershipRepository membershipRepository;

    public UserAccount registerUser(UserRegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        UserAccount user = UserAccount.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .status(UserAccount.UserStatus.PENDING)
                .build();

        UserAccount savedUser = userRepository.save(user);

        // If user selected a preferred group during registration, create membership
        if (request.getPreferredGroupId() != null) {
            UserGroup group = groupRepository.findById(request.getPreferredGroupId())
                    .orElseThrow(() -> new RuntimeException("Group not found"));

            GroupMembership membership = GroupMembership.builder()
                    .user(savedUser)
                    .group(group)
                    .role(GroupMembership.MembershipRole.MEMBER)
                    .build();
            membershipRepository.save(membership);
        }

        return savedUser;
    }

    public List<UserAccount> getAllUsers() {
        return userRepository.findAll();
    }

    public List<UserAccount> getUsersByStatus(UserAccount.UserStatus status) {
        return userRepository.findByStatus(status);
    }

    public UserAccount approveUser(Long userId) {
        UserAccount user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setStatus(UserAccount.UserStatus.APPROVED);
        return userRepository.save(user);
    }

    public UserAccount rejectUser(Long userId) {
        UserAccount user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setStatus(UserAccount.UserStatus.REJECTED);
        return userRepository.save(user);
    }

    public GroupMembership assignUserToGroup(Long userId, Long groupId) {
        UserAccount user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        UserGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        if (membershipRepository.existsByUserAndGroup(user, group)) {
            throw new RuntimeException("User is already a member of this group");
        }

        GroupMembership membership = GroupMembership.builder()
                .user(user)
                .group(group)
                .role(GroupMembership.MembershipRole.MEMBER)
                .build();

        return membershipRepository.save(membership);
    }
}
