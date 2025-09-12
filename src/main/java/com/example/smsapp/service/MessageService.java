package com.example.smsapp.service;

import com.example.smsapp.dto.GroupMessageRequest;
import com.example.smsapp.dto.SingleMessageRequest;
import com.example.smsapp.entity.GroupMembership;
import com.example.smsapp.entity.Message;
import com.example.smsapp.entity.UserGroup;
import com.example.smsapp.repository.GroupMembershipRepository;
import com.example.smsapp.repository.MessageRepository;
import com.example.smsapp.repository.UserGroupRepository;
import com.example.smsapp.util.EmailUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import java.util.List;
import java.util.Properties;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserGroupRepository groupRepository;
    private final GroupMembershipRepository membershipRepository;

    @Value("${mail.smtp.host}")
    private String smtpHost;

    @Value("${mail.smtp.port}")
    private String smtpPort;

    @Value("${mail.smtp.username}")
    private String smtpUsername;

    @Value("${mail.smtp.password}")
    private String smtpPassword;

    private Session mailSession;

    @PostConstruct
    public void initMailSession() {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", smtpHost);
        props.put("mail.smtp.port", smtpPort);

        mailSession = Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(smtpUsername, smtpPassword);
            }
        });
    }

    public Message sendSingleMessage(SingleMessageRequest request) {
        System.out.println(request.getRecipientName());
        System.out.println(request.getMessage());
        System.out.println(request.getRecipientEmail());
        Message message = Message.builder()
                .messageType(Message.MessageType.SINGLE)
                .senderName("Admin")
                .recipientPhone(request.getRecipientPhone())
                .content(request.getMessage())
                .status(Message.MessageStatus.SENT)
                .build();

        Message savedMessage = messageRepository.save(message);

        if ("EMAIL".equalsIgnoreCase(request.getChannel()) && request.getRecipientEmail() != null) {
            try {
                EmailUtil.sendEmail(
                        mailSession,
                        request.getRecipientEmail(),
                        "New Message from Group Messaging App",
                        request.getMessage()
                );
                log.info("Email sent to {}", request.getRecipientEmail());
            } catch (Exception e) {
                log.error("Failed to send email: {}", e.getMessage());
            }
        }

        log.info("Single message sent to {} ({}): {}",
                request.getRecipientName(), request.getRecipientPhone(), request.getMessage());

        return savedMessage;
    }

    public Message sendGroupMessage(GroupMessageRequest request) {
        UserGroup group = groupRepository.findById(request.getGroupId())
                .orElseThrow(() -> new RuntimeException("Group not found"));

        Message message = Message.builder()
                .messageType(Message.MessageType.GROUP)
                .senderName("Admin")
                .group(group)
                .content(request.getMessage())
                .status(Message.MessageStatus.SENT)
                .build();

        Message savedMessage = messageRepository.save(message);

        List<GroupMembership> members = membershipRepository.findByGroup(group);

        log.info("Group message sent to '{}' with {} members: {}",
                group.getName(), members.size(), request.getMessage());

        for (GroupMembership member : members) {
            log.info("  -> Sending to {}: {}",
                    member.getUser().getFullName(), member.getUser().getPhone());

            // Optional: Send email per member if needed
        }

        return savedMessage;
    }

    public List<Message> getAllMessages() {
        return messageRepository.findAll();
    }

    public List<Message> getSingleMessages() {
        return messageRepository.findByMessageTypeOrderByCreatedAtDesc(Message.MessageType.SINGLE);
    }

    public List<Message> getGroupMessages() {
        return messageRepository.findByMessageTypeOrderByCreatedAtDesc(Message.MessageType.GROUP);
    }
}
