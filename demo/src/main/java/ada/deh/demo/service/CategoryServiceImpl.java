package ada.deh.demo.service;

import ada.deh.demo.model.Category;
import ada.deh.demo.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    public Optional<Category> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return categoryRepository.findById(id);
    }

    @Override
    public Optional<Category> findByName(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        return categoryRepository.findByNamaKategori(name.trim());
    }

    @Override
    public Category create(Category category) {
        validate(category);
        if (findByName(category.getNamaKategori()).isPresent()) {
            throw new IllegalArgumentException("Kategori '" + category.getNamaKategori().trim() + "' sudah ada.");
        }
        category.setNamaKategori(category.getNamaKategori().trim());
        return categoryRepository.save(category);
    }

    @Override
    public Category update(String id, Category category) {
        Category existing = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Kategori dengan ID '" + id + "' tidak ditemukan."));
        validate(category);

        String name = category.getNamaKategori().trim();
        Optional<Category> duplicate = findByName(name);
        if (duplicate.isPresent() && !duplicate.get().getId().equals(existing.getId())) {
            throw new IllegalArgumentException("Kategori '" + name + "' sudah digunakan.");
        }

        existing.setNamaKategori(name);
        return categoryRepository.save(existing);
    }

    @Override
    public boolean delete(String id) {
        return id != null && !id.isBlank() && categoryRepository.deleteById(id);
    }

    private void validate(Category category) {
        if (category == null || category.getNamaKategori() == null || category.getNamaKategori().isBlank()) {
            throw new IllegalArgumentException("Nama kategori wajib diisi.");
        }
    }
}
