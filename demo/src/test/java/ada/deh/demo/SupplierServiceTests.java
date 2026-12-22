package ada.deh.demo;

import ada.deh.demo.model.Supplier;
import ada.deh.demo.repository.SupplierRepository;
import ada.deh.demo.service.SupplierServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SupplierServiceTests {

    @Test
    void createAndFindSupplier() {
        SupplierServiceImpl service = new SupplierServiceImpl(new InMemorySupplierRepository());

        Supplier created = service.create(new Supplier(" SUP-001 ", " PT Sumber Jaya ", " 08123456789 ", "   "));

        assertEquals("SUP-001", created.getKodeSupplier());
        assertEquals("PT Sumber Jaya", created.getNamaSupplier());
        assertEquals("08123456789", created.getKontak());
        assertNull(created.getAlamat());
        assertTrue(service.findById(created.getId()).isPresent());
        assertTrue(service.findByCode("sup-001").isPresent());
    }

    @Test
    void createRejectsBlankAndDuplicateCode() {
        SupplierServiceImpl service = new SupplierServiceImpl(new InMemorySupplierRepository());
        service.create(new Supplier("SUP-001", "PT Sumber Jaya", null, null));

        assertThrows(IllegalArgumentException.class,
                () -> service.create(new Supplier("   ", "PT Lain", null, null)));
        assertThrows(IllegalArgumentException.class,
                () -> service.create(new Supplier("SUP-002", "   ", null, null)));
        assertThrows(IllegalArgumentException.class,
                () -> service.create(new Supplier("sup-001", "PT Duplikat", null, null)));
    }

    @Test
    void updateSupplierAndRejectDuplicateCodeFromOtherSupplier() {
        SupplierServiceImpl service = new SupplierServiceImpl(new InMemorySupplierRepository());
        Supplier first = service.create(new Supplier("SUP-001", "PT Pertama", "0811", "Jakarta"));
        Supplier second = service.create(new Supplier("SUP-002", "PT Kedua", "0822", "Bandung"));

        Supplier updated = service.update(first.getId(),
                new Supplier("SUP-001", "PT Pertama Baru", "0899", "Surabaya"));
        assertEquals("PT Pertama Baru", updated.getNamaSupplier());
        assertEquals("0899", updated.getKontak());
        assertEquals("Surabaya", updated.getAlamat());

        assertThrows(IllegalArgumentException.class,
                () -> service.update(second.getId(), new Supplier("SUP-001", "PT Kedua", null, null)));
    }

    @Test
    void searchAndDeleteSupplier() {
        SupplierServiceImpl service = new SupplierServiceImpl(new InMemorySupplierRepository());
        Supplier first = service.create(new Supplier("SUP-001", "PT Sumber Makmur", "0812", "Jakarta"));
        service.create(new Supplier("SUP-002", "CV Maju Bersama", "0855", "Bandung"));

        assertEquals(1, service.search("makmur").size());
        assertEquals(1, service.search("bandung").size());
        assertEquals(2, service.search("").size());

        assertTrue(service.delete(first.getId()));
        assertFalse(service.delete(first.getId()));
        assertEquals(1, service.findAll().size());
    }

    private static class InMemorySupplierRepository implements SupplierRepository {
        private final List<Supplier> suppliers = new ArrayList<>();

        @Override
        public Optional<Supplier> findByKodeSupplier(String kodeSupplier) {
            return suppliers.stream()
                    .filter(s -> s.getKodeSupplier() != null && kodeSupplier.equalsIgnoreCase(s.getKodeSupplier()))
                    .findFirst();
        }

        @Override
        public Optional<Supplier> findByNamaSupplier(String namaSupplier) {
            return suppliers.stream()
                    .filter(s -> s.getNamaSupplier() != null && namaSupplier.equalsIgnoreCase(s.getNamaSupplier()))
                    .findFirst();
        }

        @Override
        public List<Supplier> findAll() {
            return new ArrayList<>(suppliers);
        }

        @Override
        public Optional<Supplier> findById(String id) {
            return suppliers.stream().filter(s -> s.getId().equals(id)).findFirst();
        }

        @Override
        public Supplier save(Supplier entity) {
            deleteById(entity.getId());
            suppliers.add(entity);
            return entity;
        }

        @Override
        public boolean deleteById(String id) {
            return suppliers.removeIf(s -> s.getId().equals(id));
        }

        @Override
        public boolean existsById(String id) {
            return findById(id).isPresent();
        }

        @Override
        public long count() {
            return suppliers.size();
        }
    }
}
