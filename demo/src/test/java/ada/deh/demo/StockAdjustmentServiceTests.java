package ada.deh.demo;

import ada.deh.demo.model.Item;
import ada.deh.demo.model.StockAdjustmentTransaction;
import ada.deh.demo.model.StockTransaction;
import ada.deh.demo.repository.ItemRepository;
import ada.deh.demo.repository.StockAdjustmentRepository;
import ada.deh.demo.service.ItemServiceImpl;
import ada.deh.demo.service.StockAdjustmentServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StockAdjustmentServiceTests {

    @Test
    void adjustmentIncreasesStockWhenPhysicalCountIsHigher() {
        InMemoryItemRepository itemRepository = new InMemoryItemRepository();
        Item item = new Item("BRG-001", "Barang Test", null, null, 10, 2, "pcs");
        itemRepository.save(item);
        InMemoryAdjustmentRepository adjustmentRepository = new InMemoryAdjustmentRepository();
        StockAdjustmentServiceImpl service = new StockAdjustmentServiceImpl(
                adjustmentRepository, new ItemServiceImpl(itemRepository));

        StockTransaction transaction =
                service.sesuaikanStok(item.getId(), 13, "Kelebihan hitung", "Opname bulanan");

        assertEquals(3, transaction.hitungPerubahanStok());
        assertEquals(3, transaction.getJumlah());
        assertEquals(10, transaction.getStokSebelum());
        assertEquals(13, transaction.getStokSesudah());
        assertEquals(13, itemRepository.findById(item.getId()).orElseThrow().getStok());
        assertEquals("Kelebihan hitung", ((StockAdjustmentTransaction) transaction).getAlasan());
        assertEquals(1, adjustmentRepository.findAll().size());
    }

    @Test
    void adjustmentDecreasesStockWhenPhysicalCountIsLower() {
        InMemoryItemRepository itemRepository = new InMemoryItemRepository();
        Item item = new Item("BRG-002", "Barang Rusak", null, null, 10, 2, "pcs");
        itemRepository.save(item);
        InMemoryAdjustmentRepository adjustmentRepository = new InMemoryAdjustmentRepository();
        StockAdjustmentServiceImpl service = new StockAdjustmentServiceImpl(
                adjustmentRepository, new ItemServiceImpl(itemRepository));

        StockTransaction transaction =
                service.sesuaikanStok(item.getId(), 6, "Barang rusak", "Audit gudang");

        assertEquals(-4, transaction.hitungPerubahanStok());
        assertEquals(4, transaction.getJumlah());
        assertEquals(10, transaction.getStokSebelum());
        assertEquals(6, transaction.getStokSesudah());
        assertEquals(6, itemRepository.findById(item.getId()).orElseThrow().getStok());
        assertEquals(1, adjustmentRepository.findAll().size());
    }

    @Test
    void adjustmentRejectsNegativePhysicalStock() {
        InMemoryItemRepository itemRepository = new InMemoryItemRepository();
        Item item = new Item("BRG-003", "Barang Test", null, null, 10, 2, "pcs");
        itemRepository.save(item);
        StockAdjustmentServiceImpl service = new StockAdjustmentServiceImpl(
                new InMemoryAdjustmentRepository(), new ItemServiceImpl(itemRepository));

        assertThrows(IllegalArgumentException.class,
                () -> service.sesuaikanStok(item.getId(), -1, "Salah", null));
    }

    @Test
    void adjustmentRejectsZeroDifference() {
        InMemoryItemRepository itemRepository = new InMemoryItemRepository();
        Item item = new Item("BRG-004", "Barang Test", null, null, 10, 2, "pcs");
        itemRepository.save(item);
        InMemoryAdjustmentRepository adjustmentRepository = new InMemoryAdjustmentRepository();
        StockAdjustmentServiceImpl service = new StockAdjustmentServiceImpl(
                adjustmentRepository, new ItemServiceImpl(itemRepository));

        assertThrows(IllegalArgumentException.class,
                () -> service.sesuaikanStok(item.getId(), 10, "Tidak berubah", null));
        assertEquals(0, adjustmentRepository.findAll().size());
    }

    private static class InMemoryItemRepository implements ItemRepository {
        private final List<Item> items = new ArrayList<>();

        @Override
        public Optional<Item> findByKodeBarang(String kodeBarang) {
            return items.stream().filter(item -> kodeBarang.equalsIgnoreCase(item.getKodeBarang())).findFirst();
        }

        @Override
        public List<Item> findAll() {
            return new ArrayList<>(items);
        }

        @Override
        public Optional<Item> findById(String id) {
            return items.stream().filter(item -> item.getId().equals(id)).findFirst();
        }

        @Override
        public Item save(Item entity) {
            deleteById(entity.getId());
            items.add(entity);
            return entity;
        }

        @Override
        public boolean deleteById(String id) {
            return items.removeIf(item -> item.getId().equals(id));
        }

        @Override
        public boolean existsById(String id) {
            return findById(id).isPresent();
        }

        @Override
        public long count() {
            return items.size();
        }
    }

    private static class InMemoryAdjustmentRepository implements StockAdjustmentRepository {
        private final List<StockAdjustmentTransaction> transactions = new ArrayList<>();

        @Override
        public List<StockAdjustmentTransaction> findByItemId(String itemId) {
            return transactions.stream()
                    .filter(tx -> itemId.equalsIgnoreCase(tx.getItemId()))
                    .toList();
        }

        @Override
        public List<StockAdjustmentTransaction> findAll() {
            return new ArrayList<>(transactions);
        }

        @Override
        public Optional<StockAdjustmentTransaction> findById(String id) {
            return transactions.stream().filter(tx -> tx.getId().equals(id)).findFirst();
        }

        @Override
        public StockAdjustmentTransaction save(StockAdjustmentTransaction entity) {
            deleteById(entity.getId());
            transactions.add(entity);
            return entity;
        }

        @Override
        public boolean deleteById(String id) {
            return transactions.removeIf(tx -> tx.getId().equals(id));
        }

        @Override
        public boolean existsById(String id) {
            return findById(id).isPresent();
        }

        @Override
        public long count() {
            return transactions.size();
        }
    }
}
