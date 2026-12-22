package ada.deh.demo.service.alert;

import ada.deh.demo.model.Item;

/**
 * Aturan peringatan untuk barang dengan stok habis (stok == 0).
 */
public class OutOfStockAlertRule implements StockAlertRule {

    @Override
    public String getJudul() {
        return "PERINGATAN STOK HABIS (OUT OF STOCK ALERT)";
    }

    @Override
    public String getStatusLabel() {
        return "HABIS";
    }

    @Override
    public boolean cocok(Item item) {
        return item != null && item.getStok() == 0;
    }
}
