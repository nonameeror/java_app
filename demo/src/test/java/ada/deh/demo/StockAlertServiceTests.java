package ada.deh.demo;

import ada.deh.demo.model.Item;
import ada.deh.demo.repository.ItemRepository;
import ada.deh.demo.service.ItemServiceImpl;
import ada.deh.demo.service.StockAlertService;
import ada.deh.demo.service.StockAlertServiceImpl;
import ada.deh.demo.service.alert.LowStockAlertRule;
import ada.deh.demo.service.alert.OutOfStockAlertRule;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StockAlertServiceTests {

    @Test
    void lowStockAndOutOfStockRulesClassifyItemsAccurately() {
        InMemoryItemRepository itemRepository = new InMemoryItemRepository();
        Item normal = new Item("BRG-001", "Aman", null, null, 20, 5, "pcs");
        Item batasMin = new Item("BRG-002", "Pas Minimum", null, null, 5, 5, "pcs");
        Item menipis = new Item("BRG-003", "Menipis", null, null, 2, 5, "pcs");
        Item habis = new Item("BRG-004", "Habis", null, null, 0, 5, "pcs");

        itemRepository.save(normal);
        itemRepository.save(batasMin);
        itemRepository.save(menipis);
        itemRepository.save(habis);

        StockAlertService alertService = new StockAlertServiceImpl(new ItemServiceImpl(itemRepository));

        List<Item> lowStock = alertService.cekPeringatan(new LowStockAlertRule());
        List<Item> outOfStock = alertService.cekPeringatan(new OutOfStockAlertRule());

        assertEquals(2, lowStock.size());
        assertEquals(List.of("BRG-002", "BRG-003"), lowStock.stream().map(Item::getKodeBarang).toList());

        assertEquals(1, outOfStock.size());
        assertEquals(List.of("BRG-004"), outOfStock.stream().map(Item::getKodeBarang).toList());

        assertEquals(lowStock.size(), alertService.findLowStockItems().size());
        assertEquals(outOfStock.size(), alertService.findOutOfStockItems().size());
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
}
