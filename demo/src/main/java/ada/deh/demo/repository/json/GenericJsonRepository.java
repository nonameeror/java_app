package ada.deh.demo.repository.json;

import ada.deh.demo.model.BaseEntity;
import ada.deh.demo.repository.CrudRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Generic JSON Engine untuk membaca dan menulis List entitas ke/dari file JSON.
 *
 * @param <T> Tipe entitas yang merupakan turunan dari BaseEntity
 */
public abstract class GenericJsonRepository<T extends BaseEntity> implements CrudRepository<T, String> {

    protected final ObjectMapper objectMapper;
    protected final Class<T> entityClass;
    protected final File file;
    protected final CollectionType listType;

    public GenericJsonRepository(ObjectMapper objectMapper, Class<T> entityClass, String filePath) {
        this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();
        this.entityClass = entityClass;
        this.file = new File(filePath);
        this.listType = this.objectMapper.getTypeFactory().constructCollectionType(List.class, entityClass);
        initFile();
    }

    /**
     * Memastikan folder dan file JSON awal sudah siap.
     */
    private void initFile() {
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            if (!file.exists()) {
                writeToFile(new ArrayList<>());
            }
        } catch (Exception e) {
            throw new RuntimeException("Gagal menginisialisasi file JSON pada: " + file.getAbsolutePath(), e);
        }
    }

    /**
     * Membaca seluruh data List<T> dari file JSON.
     */
    protected synchronized List<T> readAllFromFile() {
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        try {
            List<T> list = objectMapper.readValue(file, listType);
            return list != null ? new ArrayList<>(list) : new ArrayList<>();
        } catch (IOException e) {
            throw new RuntimeException("Gagal membaca file JSON: " + file.getAbsolutePath(), e);
        }
    }

    /**
     * Menulis seluruh data List<T> ke file JSON dengan format pretty-print.
     */
    protected synchronized void writeToFile(List<T> data) {
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, data != null ? data : new ArrayList<>());
        } catch (IOException e) {
            throw new RuntimeException("Gagal menulis data ke file JSON: " + file.getAbsolutePath(), e);
        }
    }

    @Override
    public synchronized List<T> findAll() {
        return readAllFromFile();
    }

    @Override
    public synchronized Optional<T> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return readAllFromFile().stream()
                .filter(item -> id.equals(item.getId()))
                .findFirst();
    }

    @Override
    public synchronized T save(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity tidak boleh bernilai null");
        }

        List<T> list = readAllFromFile();
        int existingIndex = -1;

        if (entity.getId() != null && !entity.getId().isBlank()) {
            for (int i = 0; i < list.size(); i++) {
                if (entity.getId().equals(list.get(i).getId())) {
                    existingIndex = i;
                    break;
                }
            }
        }

        if (existingIndex >= 0) {
            // Update entity lama
            entity.touchUpdatedAt();
            list.set(existingIndex, entity);
        } else {
            // Insert entity baru
            if (entity.getId() == null || entity.getId().isBlank()) {
                entity.setId(UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            }
            if (entity.getCreatedAt() == null || entity.getCreatedAt().isBlank()) {
                String now = LocalDateTime.now().toString();
                entity.setCreatedAt(now);
                entity.setUpdatedAt(now);
            }
            list.add(entity);
        }

        writeToFile(list);
        return entity;
    }

    @Override
    public synchronized boolean deleteById(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }

        List<T> list = readAllFromFile();
        boolean removed = list.removeIf(item -> id.equals(item.getId()));
        if (removed) {
            writeToFile(list);
        }
        return removed;
    }

    @Override
    public synchronized boolean existsById(String id) {
        return findById(id).isPresent();
    }

    @Override
    public synchronized long count() {
        return readAllFromFile().size();
    }
}
