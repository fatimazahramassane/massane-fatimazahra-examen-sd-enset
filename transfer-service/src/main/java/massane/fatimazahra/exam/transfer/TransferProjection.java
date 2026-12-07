package massane.fatimazahra.exam.transfer;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import static massane.fatimazahra.exam.transfer.TransferMessages.*;

@Component
@ProcessingGroup("transfer-projection")
class TransferProjection {
    private final JdbcTemplate jdbc;

    TransferProjection(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @EventHandler
    void on(Created event) {
        Details details = event.details();
        jdbc.update("""
                merge into transfers (id, beneficiary_id, rib_source, montant, description, created_at, type, statut)
                key(id) values (?, ?, ?, ?, ?, ?, ?, ?)
                """, event.id(), details.beneficiaryId(), details.ribSource(), details.montant(),
                details.description().strip(), event.date().atOffset(ZoneOffset.UTC), details.type().name(),
                Status.PENDING.name());
    }

    @EventHandler
    void on(StatusChanged event) {
        jdbc.update("update transfers set statut = ? where id = ?", event.statut().name(), event.id());
    }

    List<Transfer> all() {
        return jdbc.query("select * from transfers order by created_at desc, id", this::read);
    }

    Optional<Transfer> find(UUID id) {
        return jdbc.query("select * from transfers where id = ?", this::read, id).stream().findFirst();
    }

    private Transfer read(ResultSet row, int index) throws SQLException {
        return new Transfer(row.getObject("id", UUID.class), row.getObject("beneficiary_id", UUID.class),
                row.getString("rib_source"), row.getBigDecimal("montant"), row.getString("description"),
                row.getObject("created_at", OffsetDateTime.class).toInstant(), Type.valueOf(row.getString("type")),
                Status.valueOf(row.getString("statut")));
    }
}
