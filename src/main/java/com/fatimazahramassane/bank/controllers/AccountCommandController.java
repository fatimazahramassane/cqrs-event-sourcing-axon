package com.fatimazahramassane.bank.controllers;
import com.fatimazahramassane.bank.commands.*; import org.axonframework.commandhandling.gateway.CommandGateway; import org.springframework.web.bind.annotation.*; import java.math.BigDecimal; import java.util.UUID; import java.util.concurrent.CompletableFuture;
@RestController @RequestMapping("/commands/accounts") public class AccountCommandController {private final CommandGateway gateway;public AccountCommandController(CommandGateway g){gateway=g;} public record Amount(BigDecimal amount){} public record Status(String status){}
@PostMapping public CompletableFuture<String> create(@RequestBody Amount a){String id=UUID.randomUUID().toString();return gateway.send(new AddAccountCommand(id,a.amount())).thenApply(x->id);}
@PostMapping("/{id}/credit") public CompletableFuture<Object> credit(@PathVariable String id,@RequestBody Amount a){return gateway.send(new CreditAccountCommand(id,a.amount()));}
@PostMapping("/{id}/debit") public CompletableFuture<Object> debit(@PathVariable String id,@RequestBody Amount a){return gateway.send(new DebitAccountCommand(id,a.amount()));}
@PutMapping("/{id}/status") public CompletableFuture<Object> status(@PathVariable String id,@RequestBody Status s){return gateway.send(new UpdateAccountStatusCommand(id,s.status()));}
}