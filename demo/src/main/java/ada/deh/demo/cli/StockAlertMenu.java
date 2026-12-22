package ada.deh.demo.cli;

import ada.deh.demo.model.Item;
import ada.deh.demo.service.StockAlertService;
import ada.deh.demo.service.alert.LowStockAlertRule;
import ada.deh.demo.service.alert.OutOfStockAlertRule;
import ada.deh.demo.service.alert.StockAlertRule;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
@Profile("!test")
public class StockAlertMenu {

    private final StockAlertService stockAlertService;
    private final StockAlertRule lowStockRule = new LowStockAlertRule();
    private final StockAlertRule outOfStockRule = new OutOfStockAlertRule();

    public StockAlertMenu(StockAlertService stockAlertService) {
        this.stockAlertService = stockAlertService;
    }

    public void showLowStockAlert(Scanner scanner) {
        tampilkanPeringatan(lowStockRule, scanner);
    }

    public void showOutOfStockAlert(Scanner scanner) {
        tampilkanPeringatan(outOfStockRule, scanner);
    }

    private void tampilkanPeringatan(StockAlertRule rule, Scanner scanner) {
        System.out.println("\n===== " + rule.getJudul() + " =====");
        List<Item> items = stockAlertService.cekPeringatan(rule);

        if (items.isEmpty()) {
            System.out.println("Tidak ada barang dengan status " + rule.getStatusLabel() + ".");
            pause(scanner);
            return;
        }

        System.out.println("No | ID | Kode | Nama Barang | Stok | Min | Kekurangan | Satuan | Status");
        int no = 1;
        for (Item item : items) {
            int kekurangan = Math.max(0, item.getMinStok() - item.getStok());
            System.out.printf("%d | %s | %s | %s | %d | %d | %d | %s | %s%n",
                    no++, item.getId(), item.getKodeBarang(), item.getNamaBarang(),
                    item.getStok(), item.getMinStok(), kekurangan,
                    valueOrDash(item.getSatuan()), rule.getStatusLabel());
        }
        System.out.println("Total barang terdeteksi (" + rule.getStatusLabel() + "): " + items.size());
        pause(scanner);
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private void pause(Scanner scanner) {
        System.out.print("Tekan [ENTER] untuk kembali...");
        try {
            scanner.nextLine();
        } catch (RuntimeException ignored) {
            // Abaikan jika stdin tertutup
        }
    }
}
