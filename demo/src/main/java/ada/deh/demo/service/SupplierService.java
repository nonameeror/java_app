package ada.deh.demo.service;

import ada.deh.demo.model.Supplier;

import java.util.List;
import java.util.Optional;

public interface SupplierService {
    List<Supplier> findAll();
    Optional<Supplier> findById(String id);
    Optional<Supplier> findByCode(String code);
    List<Supplier> search(String keyword);
    Supplier create(Supplier supplier);
    Supplier update(String id, Supplier supplier);
    boolean delete(String id);
}
