package ada.deh.demo;

import ada.deh.demo.model.InboundTransaction;
import ada.deh.demo.model.Item;
import ada.deh.demo.model.StockTransaction;
import ada.deh.demo.repository.InboundTransactionRepository;
import ada.deh.demo.repository.ItemRepository;
import ada.deh.demo.service.InboundTransactionServiceImpl;
import ada.deh.demo.service.ItemServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InboundTransactionServiceTests {

    @Test
    void inboundUsesPolymorphismAndIncreasesStock() {
        InMemoryItemRepository itemRepository = new InMemoryItemRepository();
        Item item = new Item("BRG-001", "Barang Test", null, null, 10, 2, "pcs");
        itemRepository.save(item);

        InMemoryInboundRepository inboundRepository = new InMemoryInboundRepository();
        ItemServiceImpl itemService = new ItemServiceImpl(itemRepository);
        InboundTransactionServiceImpl service =
                new InboundTransactionServiceImpl(inboundRepository, itemService);

        StockTransaction transaction =
                service.catatBarangMasuk(item.getId(), 5, "PT Supplier", "Pembelian");

        assertEquals(5, transaction.hitungPerubahanStok());
        assertEquals(15, itemRepository.findById(item.getId()).orElseThrow().getStok());
        assertEquals(10, transaction.getStokSebelum());
        assertEquals(15, transaction.getStokSesudah());
        assertEquals("PT Supplier", ((InboundTransaction) transaction).getSupplier());
        assertEquals(1, inboundRepository.findAll().size());
    }

    @Test
    void inboundRejectsInvalidQuantity() {
        InMemoryItemRepository itemRepository = new InMemoryItemRepository();
        Item item = new Item("BRG-001", "Barang Test", null, null, 10, 2, "pcs");
        itemRepository.save(item);

        InboundTransactionServiceImpl service = new InboundTransactionServiceImpl(
                new InMemoryInboundRepository(), new ItemServiceImpl(itemRepository));

        assertThrows(IllegalArgumentException.class,
                () -> service.catatBarangMasuk(item.getId(), 0, null, null));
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

    private static class InMemoryInboundRepository implements InboundTransactionRepository {
        private final List<InboundTransaction> transactions = new ArrayList<>();

        @Override
        public List<InboundTransaction> findByItemId(String itemId) {
            return transactions.stream()
                    .filter(transaction -> itemId.equalsIgnoreCase(transaction.getItemId()))
                    .toList();
        }

        @Override
        public List<InboundTransaction> findAll() {
            return new ArrayList<>(transactions);
        }

        @Override
        public Optional<InboundTransaction> findById(String id) {
            return transactions.stream().filter(transaction -> transaction.getId().equals(id)).findFirst();
        }

        @Override
        public InboundTransaction save(InboundTransaction entity) {
            deleteById(entity.getId());
            transactions.add(entity);
            return entity;
        }

        @Override
        public boolean deleteById(String id) {
            return transactions.removeIf(transaction -> transaction.getId().equals(id));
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
