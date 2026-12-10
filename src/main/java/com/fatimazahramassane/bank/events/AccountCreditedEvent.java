package com.fatimazahramassane.bank.events;
public record AccountCreditedEvent(String id, java.math.BigDecimal amount) {}