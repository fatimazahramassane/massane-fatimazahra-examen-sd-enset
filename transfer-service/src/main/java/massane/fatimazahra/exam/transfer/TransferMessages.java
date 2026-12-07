package massane.fatimazahra.exam.transfer;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public interface TransferMessages {
    enum Type { NORMAL, INSTANTANE }
    enum Status { PENDING, EXECUTED, REJECTED, CANCELED }

    record Details(UUID beneficiaryId, String ribSource, BigDecimal montant, String description, Type type) {}
    record Transfer(UUID id, UUID beneficiaryId, String ribSource, BigDecimal montant, String description,
                    Instant date, Type type, Status statut) {}
    record Create(@TargetAggregateIdentifier UUID id, Details details, Instant date) {}
    record ChangeStatus(@TargetAggregateIdentifier UUID id, Status statut) {}
    record Created(UUID id, Details details, Instant date) {}
    record StatusChanged(UUID id, Status statut) {}
}
