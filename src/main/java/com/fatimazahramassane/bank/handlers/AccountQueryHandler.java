package com.fatimazahramassane.bank.handlers;
import com.fatimazahramassane.bank.queries.*; import com.fatimazahramassane.bank.entities.*; import com.fatimazahramassane.bank.repositories.*; import com.fatimazahramassane.bank.dto.*; import org.axonframework.queryhandling.QueryHandler; import org.springframework.stereotype.Component; import java.util.List;
@Component public class AccountQueryHandler {private final AccountRepository a;private final AccountOperationRepository o;public AccountQueryHandler(AccountRepository a,AccountOperationRepository o){this.a=a;this.o=o;}
@QueryHandler public Account[] handle(GetAllAccountsQuery q){return a.findAll().toArray(Account[]::new);}
@QueryHandler public AccountStatement handle(GetAccountStatementQuery q){return new AccountStatement(a.findById(q.id()).orElseThrow(),o.findByAccountIdOrderByTimestampAsc(q.id()));}
@QueryHandler public List<AccountOperation> handle(WatchAccountQuery q){return o.findByAccountIdOrderByTimestampAsc(q.id());}
}
