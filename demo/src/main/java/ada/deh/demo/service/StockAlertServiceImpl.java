package ada.deh.demo.service;

import ada.deh.demo.model.Item;
import ada.deh.demo.service.alert.LowStockAlertRule;
import ada.deh.demo.service.alert.OutOfStockAlertRule;
import ada.deh.demo.service.alert.StockAlertRule;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockAlertServiceImpl implements StockAlertService {

    private final ItemService itemService;
    private final StockAlertRule lowStockRule = new LowStockAlertRule();
    private final StockAlertRule outOfStockRule = new OutOfStockAlertRule();

    public StockAlertServiceImpl(ItemService itemService) {
        this.itemService = itemService;
    }

    @Override
    public List<Item> cekPeringatan(StockAlertRule rule) {
        if (rule == null) {
            throw new IllegalArgumentException("Aturan peringatan tidak boleh kosong.");
        }
        return itemService.findAll().stream()
                .filter(rule::cocok)
                .toList();
    }

    @Override
    public List<Item> findLowStockItems() {
        return cekPeringatan(lowStockRule);
    }

    @Override
    public List<Item> findOutOfStockItems() {
        return cekPeringatan(outOfStockRule);
    }
}
