package com.fatimazahramassane.bank.commands;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
public record CreditAccountCommand(@TargetAggregateIdentifier String id, java.math.BigDecimal amount) {}