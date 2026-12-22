package ada.deh.demo.service;

import ada.deh.demo.model.Supplier;
import ada.deh.demo.repository.SupplierRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierServiceImpl(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    @Override
    public List<Supplier> findAll() {
        return supplierRepository.findAll();
    }

    @Override
    public Optional<Supplier> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return supplierRepository.findById(id.trim());
    }

    @Override
    public Optional<Supplier> findByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return supplierRepository.findByKodeSupplier(code.trim());
    }

    @Override
    public List<Supplier> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String normalized = keyword.trim().toLowerCase(Locale.ROOT);
        return supplierRepository.findAll().stream()
                .filter(supplier -> containsIgnoreCase(supplier.getKodeSupplier(), normalized)
                        || containsIgnoreCase(supplier.getNamaSupplier(), normalized)
                        || containsIgnoreCase(supplier.getKontak(), normalized)
                        || containsIgnoreCase(supplier.getAlamat(), normalized))
                .toList();
    }

    @Override
    public Supplier create(Supplier supplier) {
        validate(supplier);
        String kode = supplier.getKodeSupplier().trim();
        if (findByCode(kode).isPresent()) {
            throw new IllegalArgumentException("Kode supplier '" + kode + "' sudah digunakan.");
        }

        supplier.setKodeSupplier(kode);
        supplier.setNamaSupplier(supplier.getNamaSupplier().trim());
        supplier.setKontak(normalizeOptional(supplier.getKontak()));
        supplier.setAlamat(normalizeOptional(supplier.getAlamat()));
        return supplierRepository.save(supplier);
    }

    @Override
    public Supplier update(String id, Supplier supplier) {
        Supplier existing = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Supplier dengan ID '" + id + "' tidak ditemukan."));
        validate(supplier);

        String kode = supplier.getKodeSupplier().trim();
        Optional<Supplier> duplicate = findByCode(kode);
        if (duplicate.isPresent() && !duplicate.get().getId().equals(existing.getId())) {
            throw new IllegalArgumentException("Kode supplier '" + kode + "' sudah digunakan.");
        }

        existing.setKodeSupplier(kode);
        existing.setNamaSupplier(supplier.getNamaSupplier().trim());
        existing.setKontak(normalizeOptional(supplier.getKontak()));
        existing.setAlamat(normalizeOptional(supplier.getAlamat()));
        return supplierRepository.save(existing);
    }

    @Override
    public boolean delete(String id) {
        return id != null && !id.isBlank() && supplierRepository.deleteById(id.trim());
    }

    private void validate(Supplier supplier) {
        if (supplier == null) {
            throw new IllegalArgumentException("Data supplier tidak boleh kosong.");
        }
        if (supplier.getKodeSupplier() == null || supplier.getKodeSupplier().isBlank()) {
            throw new IllegalArgumentException("Kode supplier wajib diisi.");
        }
        if (supplier.getNamaSupplier() == null || supplier.getNamaSupplier().isBlank()) {
            throw new IllegalArgumentException("Nama supplier wajib diisi.");
        }
    }

    private boolean containsIgnoreCase(String value, String normalizedKeyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(normalizedKeyword);
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
