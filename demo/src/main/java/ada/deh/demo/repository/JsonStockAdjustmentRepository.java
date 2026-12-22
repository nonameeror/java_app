package ada.deh.demo.repository;

import ada.deh.demo.model.StockAdjustmentTransaction;
import ada.deh.demo.repository.json.GenericJsonRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JsonStockAdjustmentRepository
        extends GenericJsonRepository<StockAdjustmentTransaction>
        implements StockAdjustmentRepository {

    private static final String DEFAULT_FILE_PATH = "data/stock_adjustments.json";

    @Autowired
    public JsonStockAdjustmentRepository(ObjectMapper objectMapper) {
        super(objectMapper, StockAdjustmentTransaction.class, DEFAULT_FILE_PATH);
    }

    public JsonStockAdjustmentRepository() {
        super(new ObjectMapper(), StockAdjustmentTransaction.class, DEFAULT_FILE_PATH);
    }

    public JsonStockAdjustmentRepository(ObjectMapper objectMapper, String customFilePath) {
        super(objectMapper, StockAdjustmentTransaction.class, customFilePath);
    }

    @Override
    public List<StockAdjustmentTransaction> findByItemId(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            return List.of();
        }
        String target = itemId.trim();
        return findAll().stream()
                .filter(tx -> tx.getItemId() != null && tx.getItemId().equalsIgnoreCase(target))
                .toList();
    }
}
