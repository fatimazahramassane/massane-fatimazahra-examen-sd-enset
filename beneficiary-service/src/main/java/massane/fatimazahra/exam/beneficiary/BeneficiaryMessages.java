package massane.fatimazahra.exam.beneficiary;

import java.util.UUID;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public interface BeneficiaryMessages {
    enum Type { PHYSIQUE, MORALE }

    record Details(String nom, String prenom, String rib, Type type) {}
    record Beneficiary(UUID id, String nom, String prenom, String rib, Type type) {}
    record Create(@TargetAggregateIdentifier UUID id, Details details) {}
    record Update(@TargetAggregateIdentifier UUID id, Details details) {}
    record Delete(@TargetAggregateIdentifier UUID id) {}
    record Created(UUID id, Details details) {}
    record Updated(UUID id, Details details) {}
    record Deleted(UUID id) {}
}
