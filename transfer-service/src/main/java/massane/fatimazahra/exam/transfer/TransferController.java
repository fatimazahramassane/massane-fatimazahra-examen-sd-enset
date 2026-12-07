package massane.fatimazahra.exam.transfer;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;
import static massane.fatimazahra.exam.transfer.TransferMessages.*;

@RestController
@RequestMapping("/api/transfers")
class TransferController {
    private final CommandGateway commands;
    private final TransferProjection projection;
    private final RestClient beneficiaries;

    TransferController(CommandGateway commands, TransferProjection projection, RestClient.Builder builder,
                       @Value("${bank.beneficiary-url:http://127.0.0.1:8081}") String beneficiaryUrl) {
        this.commands = commands;
        this.projection = projection;
        this.beneficiaries = builder.baseUrl(beneficiaryUrl).build();
    }

    @GetMapping
    List<Transfer> all() {
        return projection.all();
    }

    @GetMapping("/{id}")
    Transfer get(@PathVariable UUID id) {
        return projection.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    ResponseEntity<Map<String, UUID>> create(@RequestBody Details details) {
        validateBeneficiary(details.beneficiaryId());
        UUID id = UUID.randomUUID();
        dispatch(new Create(id, details, Instant.now()), HttpStatus.BAD_REQUEST);
        return ResponseEntity.created(URI.create("/api/transfers/" + id)).body(Map.of("id", id));
    }

    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void changeStatus(@PathVariable UUID id, @RequestBody StatusChange change) {
        get(id);
        dispatch(new ChangeStatus(id, change.statut()), HttpStatus.CONFLICT);
    }

    private void validateBeneficiary(UUID id) {
        if (id == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le bénéficiaire est requis.");
        try {
            beneficiaries.get().uri("/api/beneficiaries/{id}", id).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bénéficiaire introuvable.");
        } catch (RestClientException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Le service des bénéficiaires est indisponible.");
        }
    }

    private void dispatch(Object command, HttpStatus invalidStatus) {
        try {
            commands.send(command).get(10, TimeUnit.SECONDS);
        } catch (java.util.concurrent.ExecutionException error) {
            if (error.getCause() instanceof CommandExecutionException failure) {
                throw new ResponseStatusException(invalidStatus, failure.getMessage());
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Le service de commandes est indisponible.");
        } catch (java.util.concurrent.TimeoutException error) {
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "Délai de commande dépassé.");
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    record StatusChange(Status statut) {}
}
