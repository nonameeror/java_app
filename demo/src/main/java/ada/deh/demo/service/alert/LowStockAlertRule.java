package ada.deh.demo.service.alert;

import ada.deh.demo.model.Item;

/**
 * Aturan peringatan untuk barang dengan stok menipis (0 < stok <= minStok).
 */
public class LowStockAlertRule implements StockAlertRule {

    @Override
    public String getJudul() {
        return "PERINGATAN STOK MENIPIS (LOW STOCK ALERT)";
    }

    @Override
    public String getStatusLabel() {
        return "MENIPIS";
    }

    @Override
    public boolean cocok(Item item) {
        return item != null && item.getStok() > 0 && item.getStok() <= item.getMinStok();
    }
}
