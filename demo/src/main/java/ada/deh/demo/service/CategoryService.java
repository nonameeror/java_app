package ada.deh.demo.service;

import ada.deh.demo.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    List<Category> findAll();
    Optional<Category> findById(String id);
    Optional<Category> findByName(String name);
    Category create(Category category);
    Category update(String id, Category category);
    boolean delete(String id);
}
