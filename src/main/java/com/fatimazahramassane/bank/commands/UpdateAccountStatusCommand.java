package com.fatimazahramassane.bank.commands;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
public record UpdateAccountStatusCommand(@TargetAggregateIdentifier String id, String status) {}