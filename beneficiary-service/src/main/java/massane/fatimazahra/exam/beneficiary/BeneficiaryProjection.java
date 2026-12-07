package massane.fatimazahra.exam.beneficiary;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import static massane.fatimazahra.exam.beneficiary.BeneficiaryMessages.*;

@Component
@ProcessingGroup("beneficiary-projection")
class BeneficiaryProjection {
    private final JdbcTemplate jdbc;

    BeneficiaryProjection(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @EventHandler
    void on(Created event) {
        save(event.id(), event.details());
    }

    @EventHandler
    void on(Updated event) {
        save(event.id(), event.details());
    }

    @EventHandler
    void on(Deleted event) {
        jdbc.update("delete from beneficiaries where id = ?", event.id());
    }

    List<Beneficiary> all() {
        return jdbc.query("select * from beneficiaries order by nom, prenom, id", this::read);
    }

    Optional<Beneficiary> find(UUID id) {
        return jdbc.query("select * from beneficiaries where id = ?", this::read, id).stream().findFirst();
    }

    private void save(UUID id, Details details) {
        jdbc.update("""
                merge into beneficiaries (id, nom, prenom, rib, type) key(id)
                values (?, ?, ?, ?, ?)
                """, id, details.nom().strip(), details.prenom().strip(), details.rib(), details.type().name());
    }

    private Beneficiary read(ResultSet row, int index) throws SQLException {
        return new Beneficiary(row.getObject("id", UUID.class), row.getString("nom"), row.getString("prenom"),
                row.getString("rib"), Type.valueOf(row.getString("type")));
    }
}
