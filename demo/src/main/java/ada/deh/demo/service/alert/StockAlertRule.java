package ada.deh.demo.service.alert;

import ada.deh.demo.model.Item;

/**
 * Kontrak strategi (Strategy Pattern) untuk aturan peringatan stok.
 * Memungkinkan penambahan aturan peringatan baru tanpa mengubah logika monitoring.
 */
public interface StockAlertRule {
    String getJudul();
    String getStatusLabel();
    boolean cocok(Item item);
}
