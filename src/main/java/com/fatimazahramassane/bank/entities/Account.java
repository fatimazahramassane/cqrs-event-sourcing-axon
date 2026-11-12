package com.fatimazahramassane.bank.entities;
import jakarta.persistence.*; import java.math.BigDecimal;
@Entity public class Account { @Id public String id; public BigDecimal balance; public String status; public Account(){} public Account(String id,BigDecimal balance,String status){this.id=id;this.balance=balance;this.status=status;} }