package com.example.smsapp.provider;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SmsProvider implements MessageProvider {
    @Override
    public String send(String target, String content) {
        log.info("[SMS/WhatsApp STUB] to={} content={}", target, content);
        return "stub-sms-" + System.currentTimeMillis();
    }
}
