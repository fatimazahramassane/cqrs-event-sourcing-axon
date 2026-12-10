package com.fatimazahramassane.bank.events;
public record AccountDebitedEvent(String id, java.math.BigDecimal amount) {}