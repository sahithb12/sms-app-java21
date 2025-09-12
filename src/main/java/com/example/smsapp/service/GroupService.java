package com.example.smsapp.service;

import com.example.smsapp.dto.CreateGroupRequest;
import com.example.smsapp.entity.GroupMembership;
import com.example.smsapp.entity.UserGroup;
import com.example.smsapp.repository.GroupMembershipRepository;
import com.example.smsapp.repository.UserGroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class GroupService {
    private final UserGroupRepository groupRepository;
    private final GroupMembershipRepository membershipRepository;

    public UserGroup createGroup(CreateGroupRequest request) {
        if (groupRepository.existsByName(request.getName())) {
            throw new RuntimeException("Group name already exists");
        }

        UserGroup group = UserGroup.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        return groupRepository.save(group);
    }

    public List<UserGroup> getAllGroups() {
        return groupRepository.findAll();
    }

    public UserGroup getGroupById(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Group not found"));
    }

    public List<GroupMembership> getGroupMembers(Long groupId) {
        UserGroup group = getGroupById(groupId);
        return membershipRepository.findByGroup(group);
    }
}
