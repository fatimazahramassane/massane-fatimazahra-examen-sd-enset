package massane.fatimazahra.exam.transfer;

import java.util.List;
import java.util.UUID;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import static massane.fatimazahra.exam.transfer.TransferMessages.*;

@Configuration
class TransferTools {
    @Bean
    ToolCallbackProvider transferToolCallbacks(TransferProjection projection) {
        return MethodToolCallbackProvider.builder().toolObjects(new Consultation(projection)).build();
    }

    record Consultation(TransferProjection projection) {
        @Tool(name = "find_transfer", description = "Consulte un virement par son UUID.")
        public List<Transfer> find(@ToolParam(description = "Identifiant UUID") UUID id) {
            return projection.find(id).stream().toList();
        }

        @Tool(name = "list_transfers", description = "Liste jusqu'à 30 virements récents.")
        public List<Transfer> list() {
            return projection.all().stream().limit(30).toList();
        }
    }
}
