package ada.deh.demo.repository;

import ada.deh.demo.model.OutboundTransaction;
import ada.deh.demo.repository.json.GenericJsonRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JsonOutboundTransactionRepository
        extends GenericJsonRepository<OutboundTransaction>
        implements OutboundTransactionRepository {

    private static final String DEFAULT_FILE_PATH = "data/outbound_transactions.json";

    @Autowired
    public JsonOutboundTransactionRepository(ObjectMapper objectMapper) {
        super(objectMapper, OutboundTransaction.class, DEFAULT_FILE_PATH);
    }

    public JsonOutboundTransactionRepository() {
        super(new ObjectMapper(), OutboundTransaction.class, DEFAULT_FILE_PATH);
    }

    public JsonOutboundTransactionRepository(ObjectMapper objectMapper, String customFilePath) {
        super(objectMapper, OutboundTransaction.class, customFilePath);
    }

    @Override
    public List<OutboundTransaction> findByItemId(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            return List.of();
        }
        String target = itemId.trim();
        return findAll().stream()
                .filter(tx -> tx.getItemId() != null && tx.getItemId().equalsIgnoreCase(target))
                .toList();
    }
}
