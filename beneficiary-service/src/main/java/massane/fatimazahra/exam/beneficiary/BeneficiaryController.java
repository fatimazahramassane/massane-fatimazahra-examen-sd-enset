package massane.fatimazahra.exam.beneficiary;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static massane.fatimazahra.exam.beneficiary.BeneficiaryMessages.*;

@RestController
@RequestMapping("/api/beneficiaries")
class BeneficiaryController {
    private final CommandGateway commands;
    private final BeneficiaryProjection projection;

    BeneficiaryController(CommandGateway commands, BeneficiaryProjection projection) {
        this.commands = commands;
        this.projection = projection;
    }

    @GetMapping
    List<Beneficiary> all() {
        return projection.all();
    }

    @GetMapping("/{id}")
    Beneficiary get(@PathVariable UUID id) {
        return projection.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    ResponseEntity<Map<String, UUID>> create(@RequestBody Details details) {
        UUID id = UUID.randomUUID();
        dispatch(new Create(id, details));
        return ResponseEntity.created(URI.create("/api/beneficiaries/" + id)).body(Map.of("id", id));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void update(@PathVariable UUID id, @RequestBody Details details) {
        get(id);
        dispatch(new Update(id, details));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id) {
        get(id);
        dispatch(new Delete(id));
    }

    private void dispatch(Object command) {
        try {
            commands.send(command).get(10, TimeUnit.SECONDS);
        } catch (java.util.concurrent.ExecutionException error) {
            if (error.getCause() instanceof CommandExecutionException failure) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, failure.getMessage());
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Le service de commandes est indisponible.");
        } catch (java.util.concurrent.TimeoutException error) {
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "Délai de commande dépassé.");
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }
}
