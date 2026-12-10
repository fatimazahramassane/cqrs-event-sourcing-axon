package com.fatimazahramassane.bank.dto;
import com.fatimazahramassane.bank.entities.*; public record AccountStatement(Account account, java.util.List<AccountOperation> operations) {}