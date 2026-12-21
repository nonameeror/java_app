package ada.deh.demo;

import ada.deh.demo.model.Item;
import ada.deh.demo.model.OutboundTransaction;
import ada.deh.demo.model.StockTransaction;
import ada.deh.demo.repository.ItemRepository;
import ada.deh.demo.repository.OutboundTransactionRepository;
import ada.deh.demo.service.ItemServiceImpl;
import ada.deh.demo.service.OutboundTransactionServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OutboundTransactionServiceTests {

    @Test
    void outboundUsesPolymorphismAndDecreasesStock() {
        InMemoryItemRepository itemRepository = new InMemoryItemRepository();
        Item item = new Item("BRG-001", "Barang Test", null, null, 10, 2, "pcs");
        itemRepository.save(item);
        InMemoryOutboundRepository outboundRepository = new InMemoryOutboundRepository();
        OutboundTransactionServiceImpl service = new OutboundTransactionServiceImpl(
                outboundRepository, new ItemServiceImpl(itemRepository));

        StockTransaction transaction =
                service.catatBarangKeluar(item.getId(), 4, "Pelanggan", "Penjualan");

        assertEquals(-4, transaction.hitungPerubahanStok());
        assertEquals(6, itemRepository.findById(item.getId()).orElseThrow().getStok());
        assertEquals(10, transaction.getStokSebelum());
        assertEquals(6, transaction.getStokSesudah());
        assertEquals("Pelanggan", ((OutboundTransaction) transaction).getPenerima());
        assertEquals(1, outboundRepository.findAll().size());
    }

    @Test
    void outboundRejectsInvalidQuantity() {
        InMemoryItemRepository itemRepository = new InMemoryItemRepository();
        Item item = new Item("BRG-001", "Barang Test", null, null, 10, 2, "pcs");
        itemRepository.save(item);
        OutboundTransactionServiceImpl service = new OutboundTransactionServiceImpl(
                new InMemoryOutboundRepository(), new ItemServiceImpl(itemRepository));

        assertThrows(IllegalArgumentException.class,
                () -> service.catatBarangKeluar(item.getId(), 0, null, null));
    }

    @Test
    void outboundRejectsQuantityAboveAvailableStock() {
        InMemoryItemRepository itemRepository = new InMemoryItemRepository();
        Item item = new Item("BRG-001", "Barang Test", null, null, 3, 1, "pcs");
        itemRepository.save(item);
        InMemoryOutboundRepository outboundRepository = new InMemoryOutboundRepository();
        OutboundTransactionServiceImpl service = new OutboundTransactionServiceImpl(
                outboundRepository, new ItemServiceImpl(itemRepository));

        assertThrows(IllegalStateException.class,
                () -> service.catatBarangKeluar(item.getId(), 4, null, null));
        assertEquals(3, itemRepository.findById(item.getId()).orElseThrow().getStok());
        assertEquals(0, outboundRepository.findAll().size());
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

    private static class InMemoryOutboundRepository implements OutboundTransactionRepository {
        private final List<OutboundTransaction> transactions = new ArrayList<>();

        @Override
        public List<OutboundTransaction> findByItemId(String itemId) {
            return transactions.stream()
                    .filter(transaction -> itemId.equalsIgnoreCase(transaction.getItemId()))
                    .toList();
        }

        @Override
        public List<OutboundTransaction> findAll() {
            return new ArrayList<>(transactions);
        }

        @Override
        public Optional<OutboundTransaction> findById(String id) {
            return transactions.stream().filter(transaction -> transaction.getId().equals(id)).findFirst();
        }

        @Override
        public OutboundTransaction save(OutboundTransaction entity) {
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
