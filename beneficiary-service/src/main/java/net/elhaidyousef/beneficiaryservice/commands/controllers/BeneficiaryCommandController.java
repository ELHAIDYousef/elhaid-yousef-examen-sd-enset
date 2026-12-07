package net.elhaidyousef.beneficiaryservice.commands.controllers;

import lombok.AllArgsConstructor;
import net.elhaidyousef.beneficiaryservice.commands.commands.CreateBeneficiaryCommand;
import net.elhaidyousef.beneficiaryservice.commands.commands.DeleteBeneficiaryCommand;
import net.elhaidyousef.beneficiaryservice.commands.commands.UpdateBeneficiaryCommand;
import net.elhaidyousef.beneficiaryservice.commands.dto.CreateBeneficiaryRequestDTO;
import net.elhaidyousef.beneficiaryservice.commands.dto.UpdateBeneficiaryRequestDTO;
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
@RequestMapping("/commands/beneficiaries")
@AllArgsConstructor
public class BeneficiaryCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping("/create")
    public CompletableFuture<String> createBeneficiary(@RequestBody CreateBeneficiaryRequestDTO request) {
        return commandGateway.send(new CreateBeneficiaryCommand(UUID.randomUUID().toString(),
                request.getLastName(), request.getFirstName(), request.getRib(), request.getType()));
    }

    @PutMapping("/update/{id}")
    public CompletableFuture<String> updateBeneficiary(@PathVariable String id,
                                                       @RequestBody UpdateBeneficiaryRequestDTO request) {
        return commandGateway.send(new UpdateBeneficiaryCommand(id, request.getLastName(), request.getFirstName(),
                request.getRib(), request.getType()));
    }

    @DeleteMapping("/delete/{id}")
    public CompletableFuture<String> deleteBeneficiary(@PathVariable String id) {
        return commandGateway.send(new DeleteBeneficiaryCommand(id));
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
