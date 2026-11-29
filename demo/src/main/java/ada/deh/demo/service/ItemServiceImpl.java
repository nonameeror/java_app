package ada.deh.demo.service;

import ada.deh.demo.model.Item;
import ada.deh.demo.repository.ItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;

    public ItemServiceImpl(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Override
    public Optional<Item> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return itemRepository.findById(id);
    }

    @Override
    public Optional<Item> findByKodeBarang(String kodeBarang) {
        if (kodeBarang == null || kodeBarang.isBlank()) {
            return Optional.empty();
        }
        return itemRepository.findByKodeBarang(kodeBarang);
    }

    @Override
    public List<Item> findAll() {
        return itemRepository.findAll();
    }

    @Override
    public Item updateStock(String id, int delta) {
        Item item = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Barang dengan ID '" + id + "' tidak ditemukan."));

        int currentStock = item.getStok();
        int newStock = currentStock + delta;

        if (newStock < 0) {
            throw new IllegalStateException("Stok tidak mencukupi. Stok saat ini: " + currentStock +
                    ", permintaan perubahan: " + delta + " (hasil: " + newStock + ")");
        }

        item.setStok(newStock);
        return itemRepository.save(item);
    }

    @Override
    public Item createItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Data barang tidak boleh kosong (null).");
        }

        validateItemData(item);

        // Validasi keunikan kode barang
        if (findByKodeBarang(item.getKodeBarang()).isPresent()) {
            throw new IllegalArgumentException("Kode barang '" + item.getKodeBarang() + "' sudah terdaftar.");
        }

        return itemRepository.save(item);
    }

    @Override
    public Item updateItem(String id, Item updatedData) {
        if (updatedData == null) {
            throw new IllegalArgumentException("Data pembaruan tidak boleh kosong.");
        }

        Item existingItem = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Barang dengan ID '" + id + "' tidak ditemukan."));

        // Validasi perubahan kode barang agar tidak bertabrakan dengan barang lain
        if (updatedData.getKodeBarang() != null && !updatedData.getKodeBarang().isBlank()) {
            String newKode = updatedData.getKodeBarang().trim();
            if (!newKode.equalsIgnoreCase(existingItem.getKodeBarang())) {
                Optional<Item> duplicateCheck = findByKodeBarang(newKode);
                if (duplicateCheck.isPresent() && !duplicateCheck.get().getId().equals(existingItem.getId())) {
                    throw new IllegalArgumentException("Kode barang '" + newKode + "' sudah digunakan barang lain.");
                }
                existingItem.setKodeBarang(newKode);
            }
        }

        if (updatedData.getNamaBarang() != null && !updatedData.getNamaBarang().isBlank()) {
            existingItem.setNamaBarang(updatedData.getNamaBarang().trim());
        }

        if (updatedData.getCategoryId() != null) {
            existingItem.setCategoryId(updatedData.getCategoryId().trim());
        }

        if (updatedData.getRackId() != null) {
            existingItem.setRackId(updatedData.getRackId().trim());
        }

        if (updatedData.getSatuan() != null && !updatedData.getSatuan().isBlank()) {
            existingItem.setSatuan(updatedData.getSatuan().trim());
        }

        if (updatedData.getMinStok() >= 0) {
            existingItem.setMinStok(updatedData.getMinStok());
        }

        // Jika ada perubahan stok langsung via updateItem
        if (updatedData.getStok() >= 0) {
            existingItem.setStok(updatedData.getStok());
        }

        return itemRepository.save(existingItem);
    }

    @Override
    public boolean deleteItem(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        return itemRepository.deleteById(id);
    }

    @Override
    public List<Item> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }

        String query = keyword.toLowerCase().trim();
        return findAll().stream()
                .filter(item -> (item.getNamaBarang() != null && item.getNamaBarang().toLowerCase().contains(query)) ||
                                (item.getKodeBarang() != null && item.getKodeBarang().toLowerCase().contains(query)))
                .toList();
    }

    @Override
    public List<Item> findByCategoryId(String categoryId) {
        if (categoryId == null || categoryId.isBlank()) {
            return List.of();
        }
        String cat = categoryId.trim();
        return findAll().stream()
                .filter(item -> item.getCategoryId() != null && item.getCategoryId().equalsIgnoreCase(cat))
                .toList();
    }

    @Override
    public List<Item> findByRackId(String rackId) {
        if (rackId == null || rackId.isBlank()) {
            return List.of();
        }
        String rack = rackId.trim();
        return findAll().stream()
                .filter(item -> item.getRackId() != null && item.getRackId().equalsIgnoreCase(rack))
                .toList();
    }

    @Override
    public List<Item> findLowStockItems() {
        return findAll().stream()
                .filter(item -> item.getStok() <= item.getMinStok())
                .toList();
    }

    private void validateItemData(Item item) {
        if (item.getKodeBarang() == null || item.getKodeBarang().isBlank()) {
            throw new IllegalArgumentException("Kode barang wajib diisi.");
        }
        if (item.getNamaBarang() == null || item.getNamaBarang().isBlank()) {
            throw new IllegalArgumentException("Nama barang wajib diisi.");
        }
        if (item.getStok() < 0) {
            throw new IllegalArgumentException("Stok awal tidak boleh kurang dari 0.");
        }
        if (item.getMinStok() < 0) {
            throw new IllegalArgumentException("Minimum stok tidak boleh kurang dari 0.");
        }
    }
}
