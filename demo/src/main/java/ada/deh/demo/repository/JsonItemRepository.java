package ada.deh.demo.repository;

import ada.deh.demo.model.Item;
import ada.deh.demo.repository.json.GenericJsonRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JsonItemRepository extends GenericJsonRepository<Item> implements ItemRepository {

    private static final String DEFAULT_FILE_PATH = "data/items.json";

    @Autowired
    public JsonItemRepository(ObjectMapper objectMapper) {
        super(objectMapper, Item.class, DEFAULT_FILE_PATH);
    }

    public JsonItemRepository() {
        super(new ObjectMapper(), Item.class, DEFAULT_FILE_PATH);
    }

    public JsonItemRepository(ObjectMapper objectMapper, String customFilePath) {
        super(objectMapper, Item.class, customFilePath);
    }

    @Override
    public Optional<Item> findByKodeBarang(String kodeBarang) {
        if (kodeBarang == null || kodeBarang.isBlank()) {
            return Optional.empty();
        }
        return findAll().stream()
                .filter(item -> kodeBarang.equalsIgnoreCase(item.getKodeBarang()))
                .findFirst();
    }
}
