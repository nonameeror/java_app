package ada.deh.demo.repository;

import ada.deh.demo.model.Category;

import java.util.Optional;

public interface CategoryRepository extends CrudRepository<Category, String> {
    Optional<Category> findByNamaKategori(String namaKategori);
}
