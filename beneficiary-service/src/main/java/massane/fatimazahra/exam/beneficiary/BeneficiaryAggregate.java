package massane.fatimazahra.exam.beneficiary;

import java.util.UUID;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;
import static massane.fatimazahra.exam.beneficiary.BeneficiaryMessages.*;

@Aggregate
public class BeneficiaryAggregate {
    @AggregateIdentifier
    private UUID id;
    private boolean deleted;

    protected BeneficiaryAggregate() {}

    @CommandHandler
    public BeneficiaryAggregate(Create command) {
        validate(command.details());
        apply(new Created(command.id(), command.details()));
    }

    @CommandHandler
    void update(Update command) {
        requireActive();
        validate(command.details());
        apply(new Updated(id, command.details()));
    }

    @CommandHandler
    void delete(Delete command) {
        requireActive();
        apply(new Deleted(id));
    }

    @EventSourcingHandler
    void on(Created event) {
        id = event.id();
    }

    @EventSourcingHandler
    void on(Deleted event) {
        deleted = true;
    }

    private void requireActive() {
        if (deleted) throw new IllegalStateException("Ce bénéficiaire a été supprimé.");
    }

    private static void validate(Details details) {
        if (details == null || details.type() == null
                || !validText(details.nom()) || !validText(details.prenom())) {
            throw new IllegalArgumentException("Le nom, le prénom et le type sont requis.");
        }
        if (!validRib(details.rib())) {
            throw new IllegalArgumentException("Le RIB doit contenir 24 chiffres et ne peut pas être nul.");
        }
    }

    private static boolean validText(String value) {
        return value != null && !value.isBlank() && value.length() <= 100;
    }

    private static boolean validRib(String rib) {
        return rib != null && rib.matches("[0-9]{24}") && !rib.equals("0".repeat(24));
    }
}
