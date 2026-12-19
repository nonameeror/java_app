package ada.deh.demo.repository;

import ada.deh.demo.model.InboundTransaction;
import ada.deh.demo.repository.json.GenericJsonRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JsonInboundTransactionRepository
        extends GenericJsonRepository<InboundTransaction>
        implements InboundTransactionRepository {

    private static final String DEFAULT_FILE_PATH = "data/inbound_transactions.json";

    @Autowired
    public JsonInboundTransactionRepository(ObjectMapper objectMapper) {
        super(objectMapper, InboundTransaction.class, DEFAULT_FILE_PATH);
    }

    public JsonInboundTransactionRepository() {
        super(new ObjectMapper(), InboundTransaction.class, DEFAULT_FILE_PATH);
    }

    public JsonInboundTransactionRepository(ObjectMapper objectMapper, String customFilePath) {
        super(objectMapper, InboundTransaction.class, customFilePath);
    }

    @Override
    public List<InboundTransaction> findByItemId(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            return List.of();
        }
        String target = itemId.trim();
        return findAll().stream()
                .filter(tx -> tx.getItemId() != null && tx.getItemId().equalsIgnoreCase(target))
                .toList();
    }
}
