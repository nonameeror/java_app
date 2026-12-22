package ada.deh.demo.service;

import ada.deh.demo.model.Item;
import ada.deh.demo.service.alert.StockAlertRule;

import java.util.List;

public interface StockAlertService {
    List<Item> cekPeringatan(StockAlertRule rule);
    List<Item> findLowStockItems();
    List<Item> findOutOfStockItems();
}
