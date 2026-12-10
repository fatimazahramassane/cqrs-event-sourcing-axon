package com.fatimazahramassane.bank.commands;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
public record AddAccountCommand(@TargetAggregateIdentifier String id, java.math.BigDecimal amount) {}