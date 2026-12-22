package ada.deh.demo.repository;

import ada.deh.demo.model.Supplier;
import ada.deh.demo.repository.json.GenericJsonRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JsonSupplierRepository extends GenericJsonRepository<Supplier> implements SupplierRepository {

    private static final String DEFAULT_FILE_PATH = "data/suppliers.json";

    @Autowired
    public JsonSupplierRepository(ObjectMapper objectMapper) {
        super(objectMapper, Supplier.class, DEFAULT_FILE_PATH);
    }

    public JsonSupplierRepository() {
        super(new ObjectMapper(), Supplier.class, DEFAULT_FILE_PATH);
    }

    @Override
    public Optional<Supplier> findByKodeSupplier(String kodeSupplier) {
        if (kodeSupplier == null || kodeSupplier.isBlank()) {
            return Optional.empty();
        }
        String normalized = kodeSupplier.trim();
        return findAll().stream()
                .filter(supplier -> supplier.getKodeSupplier() != null
                        && normalized.equalsIgnoreCase(supplier.getKodeSupplier().trim()))
                .findFirst();
    }

    @Override
    public Optional<Supplier> findByNamaSupplier(String namaSupplier) {
        if (namaSupplier == null || namaSupplier.isBlank()) {
            return Optional.empty();
        }
        String normalized = namaSupplier.trim();
        return findAll().stream()
                .filter(supplier -> supplier.getNamaSupplier() != null
                        && normalized.equalsIgnoreCase(supplier.getNamaSupplier().trim()))
                .findFirst();
    }
}
