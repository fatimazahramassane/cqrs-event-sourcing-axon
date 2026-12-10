package com.fatimazahramassane.bank.handlers;
import com.fatimazahramassane.bank.events.*; import com.fatimazahramassane.bank.entities.*; import com.fatimazahramassane.bank.repositories.*; import com.fatimazahramassane.bank.queries.*;
import org.axonframework.eventhandling.*; import org.axonframework.queryhandling.QueryUpdateEmitter; import org.springframework.stereotype.Component; import java.math.BigDecimal; import java.time.Instant;
@Component public class AccountEventHandler {
 private final AccountRepository accounts; private final AccountOperationRepository operations; private final QueryUpdateEmitter emitter;
 public AccountEventHandler(AccountRepository a,AccountOperationRepository o,QueryUpdateEmitter e){accounts=a;operations=o;emitter=e;}
 @EventHandler public void on(AccountCreatedEvent e){accounts.save(new Account(e.id(),e.amount(),"CREATED"));}
 @EventHandler public void on(AccountActivatedEvent e){status(e.id(),"ACTIVATED");}
 @EventHandler public void on(AccountStatusUpdatedEvent e){status(e.id(),e.status());}
 private void status(String id,String s){Account a=accounts.findById(id).orElseThrow();a.status=s;accounts.save(a);}
 @EventHandler public void on(AccountCreditedEvent e, EventMessage<?> m){operation(e.id(),e.amount(),"CREDIT",m);}
 @EventHandler public void on(AccountDebitedEvent e, EventMessage<?> m){operation(e.id(),e.amount(),"DEBIT",m);}
 private void operation(String id,BigDecimal amount,String type,EventMessage<?> m){if(operations.existsById(m.getIdentifier()))return;Account a=accounts.findById(id).orElseThrow();a.balance=type.equals("CREDIT")?a.balance.add(amount):a.balance.subtract(amount);accounts.save(a);AccountOperation o=operations.save(new AccountOperation(m.getIdentifier(),id,type,amount,m.getTimestamp()));emitter.emit(WatchAccountQuery.class,q->q.id().equals(id),o);}
}