package ada.deh.demo.cli;

import ada.deh.demo.cli.TablePrinter.Alignment;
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

        boolean navigatedPagination = CliPaginator.paginate(
                items,
                CliPaginator.PAGE_SIZE,
                "barang",
                "Tidak ada barang dengan status " + rule.getStatusLabel() + ".",
                scanner,
                page -> {
                    printAlertTable(page.items(), page.startItemNumber(), rule);
                    System.out.println("Total barang terdeteksi (" + rule.getStatusLabel() + "): " + page.totalItems());
                }
        );

        if (!navigatedPagination) {
            pause(scanner);
        }
    }

    private void printAlertTable(List<Item> items, int startNumber, StockAlertRule rule) {
        TablePrinter table = TablePrinter.of(
                new String[]{"No", "ID", "Kode", "Nama Barang", "Stok", "Min", "Kekurangan", "Satuan", "Status"},
                new Alignment[]{
                        Alignment.RIGHT, Alignment.LEFT, Alignment.LEFT, Alignment.LEFT,
                        Alignment.RIGHT, Alignment.RIGHT, Alignment.RIGHT, Alignment.LEFT, Alignment.LEFT
                }
        );
        int no = startNumber;
        for (Item item : items) {
            int kekurangan = Math.max(0, item.getMinStok() - item.getStok());
            table.addRow(
                    no++,
                    valueOrDash(item.getId()),
                    valueOrDash(item.getKodeBarang()),
                    TablePrinter.truncate(valueOrDash(item.getNamaBarang()), TablePrinter.DEFAULT_MAX_NAME_LENGTH),
                    TablePrinter.formatStock(item.getStok(), item.getMinStok()),
                    item.getMinStok(),
                    kekurangan,
                    valueOrDash(item.getSatuan()),
                    rule.getStatusLabel()
            );
        }
        System.out.println();
        table.print();
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private void pause(Scanner scanner) {
        System.out.print("\nTekan [ENTER] untuk kembali...");
        try {
            scanner.nextLine();
        } catch (RuntimeException ignored) {
            // Abaikan jika stdin tertutup
        }
    }
}
