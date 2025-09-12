package com.example.smsapp.repository;

import com.example.smsapp.entity.Message;
import com.example.smsapp.entity.UserGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByMessageTypeOrderByCreatedAtDesc(Message.MessageType messageType);
    List<Message> findByGroupOrderByCreatedAtDesc(UserGroup group);
    List<Message> findByRecipientPhoneOrderByCreatedAtDesc(String recipientPhone);
}
