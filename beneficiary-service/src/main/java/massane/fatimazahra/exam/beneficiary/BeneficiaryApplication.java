package massane.fatimazahra.exam.beneficiary;

import java.util.Map;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BeneficiaryApplication {
    public static void main(String[] args) {
        SpringApplication.run(BeneficiaryApplication.class, args);
    }

    @Bean
    ToolCallbackProvider consultationTools() {
        return MethodToolCallbackProvider.builder().toolObjects(new Consultation()).build();
    }

    static class Consultation {
        // Donnée fictive utilisée pour vérifier le transport MCP sans appeler OpenAI.
        private final Map<String, Beneficiary> examples;

        Consultation() {
            Beneficiary example = new Beneficiary("BEN-001", "Amal Démo");
            examples = Map.of(example.id(), example);
        }

        @Tool(name = "find_beneficiary", description = "Consulte un bénéficiaire de démonstration par son identifiant.")
        Lookup find(@ToolParam(description = "Identifiant exact") String id) {
            Beneficiary result = examples.get(id.strip());
            return new Lookup(result != null, result);
        }
    }

    record Lookup(boolean found, Beneficiary result) {}
    record Beneficiary(String id, String name) {}
}
