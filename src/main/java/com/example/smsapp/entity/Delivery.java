package com.example.smsapp.entity;

import com.example.smsapp.enums.DeliveryStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity @Table(name = "deliveries")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Delivery {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false) @JoinColumn(name="message_id")
    private Message message;

    @ManyToOne(optional=false) @JoinColumn(name="user_id")
    private UserAccount user;

    @Column(length=40)
    private String provider;

    @Column(name="provider_msg_id", length=120)
    private String providerMsgId;

    @Enumerated(EnumType.STRING) @Column(nullable=false, length=16)
    private DeliveryStatus status = DeliveryStatus.QUEUED;

    @Column(name="error_reason", length=255)
    private String errorReason;

    @Column(name="sent_at")
    private Instant sentAt;
}
