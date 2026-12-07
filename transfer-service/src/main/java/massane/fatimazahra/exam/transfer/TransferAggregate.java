package massane.fatimazahra.exam.transfer;

import java.math.BigDecimal;
import java.util.UUID;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;
import static massane.fatimazahra.exam.transfer.TransferMessages.*;

@Aggregate
public class TransferAggregate {
    private static final BigDecimal MINIMUM = new BigDecimal("100");
    private static final BigDecimal SIMULATED_BALANCE = new BigDecimal("10000");
    @AggregateIdentifier
    private UUID id;
    private BigDecimal amount;
    private Status status;

    protected TransferAggregate() {}

    @CommandHandler
    public TransferAggregate(Create command) {
        Details details = command.details();
        if (details == null || details.beneficiaryId() == null || details.type() == null
                || details.ribSource() == null || !details.ribSource().matches("[0-9]{24}")
                || details.description() == null || details.description().isBlank()
                || details.description().length() > 500) {
            throw new IllegalArgumentException("Le bénéficiaire, le RIB source, le type et la description sont requis.");
        }
        BigDecimal amount = details.montant();
        if (amount == null || amount.compareTo(MINIMUM) <= 0 || amount.scale() > 2
                || amount.compareTo(new BigDecimal("9999999999999999.99")) > 0) {
            throw new IllegalArgumentException("Le montant doit être supérieur à 100 DH, avec au plus deux décimales.");
        }
        apply(new Created(command.id(), details, command.date()));
    }

    @CommandHandler
    void changeStatus(ChangeStatus command) {
        Status target = command.statut();
        if (status != Status.PENDING || target == null || target == Status.PENDING) {
            throw new IllegalStateException("Seul un virement en attente peut passer à un statut final.");
        }
        Status result = target == Status.EXECUTED && !hasSufficientBalance(amount) ? Status.REJECTED : target;
        apply(new StatusChanged(id, result));
    }

    @EventSourcingHandler
    void on(Created event) {
        id = event.id();
        amount = event.details().montant();
        status = Status.PENDING;
    }

    @EventSourcingHandler
    void on(StatusChanged event) {
        status = event.statut();
    }

    private boolean hasSufficientBalance(BigDecimal amount) {
        return amount.compareTo(SIMULATED_BALANCE) <= 0;
    }
}
