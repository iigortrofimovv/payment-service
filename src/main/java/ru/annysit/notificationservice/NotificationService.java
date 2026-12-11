package ru.annysit.notificationservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;


@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @KafkaListener(topics = "payment-created")
    public void sendNotificationIfCreated(PaymentCratedEvent paymentCratedEvent) {
        logger.info("Платеж пошел: {}", paymentCratedEvent);
    }

    @KafkaListener(topics = "payment-succeed")
    public void sendNotificationIfSucceed(PaymentSucceedEvent paymentSucceedEvent) {
        logger.info("Платеж прошел: {}", paymentSucceedEvent);
    }
}
