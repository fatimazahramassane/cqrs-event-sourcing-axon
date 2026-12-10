package com.fatimazahramassane.bank.commands;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
public record DebitAccountCommand(@TargetAggregateIdentifier String id, java.math.BigDecimal amount) {}