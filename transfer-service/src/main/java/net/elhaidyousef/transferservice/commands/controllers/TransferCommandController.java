package net.elhaidyousef.transferservice.commands.controllers;

import lombok.AllArgsConstructor;
import net.elhaidyousef.transferservice.commands.commands.CreateTransferCommand;
import net.elhaidyousef.transferservice.commands.commands.UpdateTransferStatusCommand;
import net.elhaidyousef.transferservice.commands.dto.CreateTransferRequestDTO;
import net.elhaidyousef.transferservice.commands.dto.UpdateTransferStatusRequestDTO;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

/**
 *
 * @author Yousef ELHAID
 */
@RestController
@RequestMapping("/commands/transfers")
@AllArgsConstructor
public class TransferCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping("/create")
    public CompletableFuture<String> createTransfer(@RequestBody CreateTransferRequestDTO request) {
        return commandGateway.send(new CreateTransferCommand(UUID.randomUUID().toString(), request.getBeneficiaryId(),
                request.getSourceRib(), request.getAmount(), request.getDescription(), request.getType()));
    }

    @PutMapping("/status/{id}")
    public CompletableFuture<String> updateStatus(@PathVariable String id,
                                                  @RequestBody UpdateTransferStatusRequestDTO request) {
        return commandGateway.send(new UpdateTransferStatusCommand(id, request.getStatus()));
    }

    @GetMapping("/events/{id}")
    public Stream<Object> eventStore(@PathVariable String id) {
        return eventStore.readEvents(id).asStream().map(Object.class::cast);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception exception) {
        HttpStatus status = exception instanceof CommandExecutionException
                || exception instanceof AggregateNotFoundException
                || exception instanceof IllegalArgumentException
                ? HttpStatus.BAD_REQUEST : HttpStatus.INTERNAL_SERVER_ERROR;
        return new ResponseEntity<>(exception.getMessage(), status);
    }
}
