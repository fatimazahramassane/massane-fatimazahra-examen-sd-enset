package massane.fatimazahra.exam.transfer;

import java.util.Map;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TransferApplication {
    public static void main(String[] args) {
        SpringApplication.run(TransferApplication.class, args);
    }

    @Bean
    ToolCallbackProvider consultationTools() {
        return MethodToolCallbackProvider.builder().toolObjects(new Consultation()).build();
    }

    static class Consultation {
        // Donnée fictive utilisée pour vérifier le transport MCP sans appeler OpenAI.
        private final Map<String, Transfer> examples;

        Consultation() {
            Transfer example = new Transfer("VIR-001", "BEN-001", "125.00", "MAD", "EXECUTE");
            examples = Map.of(example.id(), example);
        }

        @Tool(name = "find_transfer", description = "Consulte un virement de démonstration par son identifiant.")
        Lookup find(@ToolParam(description = "Identifiant exact") String id) {
            Transfer result = examples.get(id.strip());
            return new Lookup(result != null, result);
        }
    }

    record Lookup(boolean found, Transfer result) {}
    record Transfer(String id, String beneficiaryId, String amount, String currency, String status) {}
}
