package ada.deh.demo.service;

import ada.deh.demo.model.Item;

import java.util.List;
import java.util.Optional;

public interface ItemService {

    // Pencarian Dasar & Pengambilan Data
    Optional<Item> findById(String id);
    Optional<Item> findByKodeBarang(String kodeBarang);
    List<Item> findAll();

    // Operasi Stok
    Item updateStock(String id, int delta);

    // CRUD Master Barang
    Item createItem(Item item);
    Item updateItem(String id, Item item);
    boolean deleteItem(String id);

    // Fitur Pencarian & Filter
    List<Item> search(String keyword);
    List<Item> findByCategoryId(String categoryId);
    List<Item> findByRackId(String rackId);
    List<Item> findLowStockItems();
}
