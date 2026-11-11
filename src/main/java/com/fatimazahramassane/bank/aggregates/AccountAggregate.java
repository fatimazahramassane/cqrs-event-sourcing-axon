package com.fatimazahramassane.bank.aggregates;
import com.fatimazahramassane.bank.commands.*;
import com.fatimazahramassane.bank.events.*;
import java.math.BigDecimal;
import org.axonframework.spring.stereotype.Aggregate;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;
@Aggregate public class AccountAggregate {
 @AggregateIdentifier private String id; private BigDecimal balance; private String status;
 protected AccountAggregate() {}
 @CommandHandler public AccountAggregate(AddAccountCommand c) { if(c.amount()==null || c.amount().signum()<0) throw new IllegalArgumentException("Invalid initial balance"); apply(new AccountCreatedEvent(c.id(),c.amount())); apply(new AccountActivatedEvent(c.id())); }
 private void check(BigDecimal a) { if(!"ACTIVATED".equals(status)||a==null||a.signum()<=0) throw new IllegalArgumentException("Inactive account or invalid amount"); }
 @CommandHandler public void handle(CreditAccountCommand c) {check(c.amount());apply(new AccountCreditedEvent(id,c.amount()));}
 @CommandHandler public void handle(DebitAccountCommand c) {check(c.amount());if(balance.compareTo(c.amount())<0)throw new IllegalArgumentException("Insufficient balance");apply(new AccountDebitedEvent(id,c.amount()));}
 @CommandHandler public void handle(UpdateAccountStatusCommand c) {if(!java.util.Set.of("ACTIVATED","SUSPENDED","CLOSED").contains(c.status())||"CLOSED".equals(status))throw new IllegalArgumentException("Invalid status transition");apply(new AccountStatusUpdatedEvent(id,c.status()));}
 @EventSourcingHandler public void on(AccountCreatedEvent e) {id=e.id();balance=e.amount();status="CREATED";}
 @EventSourcingHandler public void on(AccountActivatedEvent e) {status="ACTIVATED";}
 @EventSourcingHandler public void on(AccountCreditedEvent e) {balance=balance.add(e.amount());}
 @EventSourcingHandler public void on(AccountDebitedEvent e) {balance=balance.subtract(e.amount());}
 @EventSourcingHandler public void on(AccountStatusUpdatedEvent e) {status=e.status();}
}