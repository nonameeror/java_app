package ada.deh.demo.repository;

import ada.deh.demo.model.Supplier;

import java.util.Optional;

public interface SupplierRepository extends CrudRepository<Supplier, String> {
    Optional<Supplier> findByKodeSupplier(String kodeSupplier);
    Optional<Supplier> findByNamaSupplier(String namaSupplier);
}
