package ru.annysit.notificationservice;

import java.math.BigDecimal;

public record PaymentCratedEvent(String id, String from, String to, BigDecimal amount) {
}
