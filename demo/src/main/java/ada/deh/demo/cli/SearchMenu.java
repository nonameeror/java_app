package ada.deh.demo.cli;

import ada.deh.demo.cli.TablePrinter.Alignment;
import ada.deh.demo.model.Item;
import ada.deh.demo.service.ItemService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
@Profile("!test")
public class SearchMenu {

    private final ItemService itemService;

    public SearchMenu(ItemService itemService) {
        this.itemService = itemService;
    }

    public boolean show(Scanner scanner) {
        System.out.println("\n===== PENCARIAN BARANG =====");
        System.out.print("Masukkan kata kunci (kode atau nama barang): ");
        String keyword = scanner.nextLine().trim();
        List<Item> results = itemService.search(keyword);

        return CliPaginator.paginate(
                results,
                CliPaginator.PAGE_SIZE,
                "barang",
                "Barang tidak ditemukan.",
                scanner,
                page -> printItemsTable(page.items(), page.startItemNumber())
        );
    }

    private void printItemsTable(List<Item> items, int startNumber) {
        TablePrinter table = TablePrinter.of(
                new String[]{"No", "ID", "Kode", "Nama", "Kategori", "Rak", "Stok", "Min", "Satuan"},
                new Alignment[]{
                        Alignment.RIGHT, Alignment.LEFT, Alignment.LEFT, Alignment.LEFT,
                        Alignment.LEFT, Alignment.LEFT, Alignment.RIGHT, Alignment.RIGHT, Alignment.LEFT
                }
        );

        boolean hasLowStock = false;
        int no = startNumber;
        for (Item item : items) {
            if (item.getStok() <= item.getMinStok()) {
                hasLowStock = true;
            }
            table.addRow(
                    no++,
                    valueOrDash(item.getId()),
                    valueOrDash(item.getKodeBarang()),
                    TablePrinter.truncate(valueOrDash(item.getNamaBarang()), TablePrinter.DEFAULT_MAX_NAME_LENGTH),
                    valueOrDash(item.getCategoryId()),
                    valueOrDash(item.getRackId()),
                    TablePrinter.formatStock(item.getStok(), item.getMinStok()),
                    item.getMinStok(),
                    valueOrDash(item.getSatuan())
            );
        }

        System.out.println();
        table.print();
        if (hasLowStock) {
            System.out.println(TablePrinter.ANSI_RED + "* Stok menipis (Stok <= Min)" + TablePrinter.ANSI_RESET);
        }
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
