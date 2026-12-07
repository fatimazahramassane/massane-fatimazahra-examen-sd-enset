package massane.fatimazahra.exam.beneficiary;

import java.util.List;
import java.util.UUID;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import static massane.fatimazahra.exam.beneficiary.BeneficiaryMessages.*;

@Configuration
class BeneficiaryTools {
    @Bean
    ToolCallbackProvider beneficiaryToolCallbacks(BeneficiaryProjection projection) {
        return MethodToolCallbackProvider.builder().toolObjects(new Consultation(projection)).build();
    }

    record Consultation(BeneficiaryProjection projection) {
        @Tool(name = "find_beneficiary", description = "Consulte un bénéficiaire par son UUID.")
        public List<Beneficiary> find(@ToolParam(description = "Identifiant UUID") UUID id) {
            return projection.find(id).stream().toList();
        }

        @Tool(name = "list_beneficiaries", description = "Liste jusqu'à 30 bénéficiaires.")
        public List<Beneficiary> list() {
            return projection.all().stream().limit(30).toList();
        }
    }
}
