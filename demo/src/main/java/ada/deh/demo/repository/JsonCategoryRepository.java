package ada.deh.demo.repository;

import ada.deh.demo.model.Category;
import ada.deh.demo.repository.json.GenericJsonRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JsonCategoryRepository extends GenericJsonRepository<Category> implements CategoryRepository {

    private static final String DEFAULT_FILE_PATH = "data/categories.json";

    @Autowired
    public JsonCategoryRepository(ObjectMapper objectMapper) {
        super(objectMapper, Category.class, DEFAULT_FILE_PATH);
    }

    public JsonCategoryRepository() {
        super(new ObjectMapper(), Category.class, DEFAULT_FILE_PATH);
    }

    @Override
    public Optional<Category> findByNamaKategori(String namaKategori) {
        if (namaKategori == null || namaKategori.isBlank()) {
            return Optional.empty();
        }
        return findAll().stream()
                .filter(category -> category.getNamaKategori() != null
                        && namaKategori.equalsIgnoreCase(category.getNamaKategori().trim()))
                .findFirst();
    }
}
