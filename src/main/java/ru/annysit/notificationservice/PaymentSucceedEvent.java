package ru.annysit.notificationservice;

import java.math.BigDecimal;

public record PaymentSucceedEvent(String id, String from, String to, BigDecimal amount) {
}
