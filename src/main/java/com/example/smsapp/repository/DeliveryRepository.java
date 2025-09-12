package com.example.smsapp.repository;

import com.example.smsapp.entity.Delivery;
import com.example.smsapp.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findAllByMessage(Message message);
}
