package ada.deh.demo.cli;

import ada.deh.demo.cli.TablePrinter.Alignment;
import ada.deh.demo.model.Category;
import ada.deh.demo.model.Item;
import ada.deh.demo.service.CategoryService;
import ada.deh.demo.service.ItemService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
@Profile("!test")
public class CliMenuRunner implements CommandLineRunner {

    private final Scanner scanner = new Scanner(System.in);
    private final ItemService itemService;
    private final CategoryService categoryService;
    private final SearchMenu searchMenu;
    private final RackMenu rackMenu;
    private final SupplierMenu supplierMenu;
    private final InboundMenu inboundMenu;
    private final OutboundMenu outboundMenu;
    private final StockAdjustmentMenu stockAdjustmentMenu;
    private final StockAlertMenu stockAlertMenu;

    public CliMenuRunner(ItemService itemService, CategoryService categoryService,
                         SearchMenu searchMenu, RackMenu rackMenu, SupplierMenu supplierMenu,
                         InboundMenu inboundMenu, OutboundMenu outboundMenu,
                         StockAdjustmentMenu stockAdjustmentMenu, StockAlertMenu stockAlertMenu) {
        this.itemService = itemService;
        this.categoryService = categoryService;
        this.searchMenu = searchMenu;
        this.rackMenu = rackMenu;
        this.supplierMenu = supplierMenu;
        this.inboundMenu = inboundMenu;
        this.outboundMenu = outboundMenu;
        this.stockAdjustmentMenu = stockAdjustmentMenu;
        this.stockAlertMenu = stockAlertMenu;
    }

    @Override
    public void run(String... args) {
        boolean running = true;

        while (running) {
            displayMainMenu();
            System.out.print("Pilih menu [0-10]: ");
            String input = readLine();

            switch (input) {
                case "1" -> itemCrudMenu();
                case "2" -> categoryCrudMenu();
                case "3" -> rackMenu.show(scanner);
                case "4" -> supplierMenu.show(scanner);
                case "5" -> inboundMenu.show(scanner);
                case "6" -> outboundMenu.show(scanner);
                case "7" -> stockAdjustmentMenu.show(scanner);
                case "8" -> stockAlertMenu.showLowStockAlert(scanner);
                case "9" -> stockAlertMenu.showOutOfStockAlert(scanner);
                case "10" -> {
                    boolean navigatedPagination = false;
                    try {
                        navigatedPagination = searchMenu.show(scanner);
                    } catch (RuntimeException e) {
                        System.out.println("[!] " + e.getMessage());
                    }
                    if (!navigatedPagination) {
                        pause();
                    }
                }
                case "0" -> {
                    System.out.println("\n===================================================== ");
                    System.out.println("  Terima kasih telah menggunakan sistem inventaris.  ");
                    System.out.println("  Sampai jumpa!                                      ");
                    System.out.println("===================================================== ");
                    running = false;
                }
                default -> {
                    System.out.println("\n[!] Pilihan tidak valid. Silakan masukkan angka 0 - 10.");
                    pause();
                }
            }
        }
    }

    private void itemCrudMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n===== MANAJEMEN MASTER BARANG =====");
            System.out.println("1. Tambah Barang");
            System.out.println("2. Lihat Semua Barang");
            System.out.println("3. Cari Barang");
            System.out.println("4. Ubah Barang");
            System.out.println("5. Hapus Barang");
            System.out.println("0. Kembali");
            System.out.print("Pilih: ");

            boolean navigatedPagination = false;
            try {
                switch (readLine()) {
                    case "1" -> createItem();
                    case "2" -> navigatedPagination = listItems();
                    case "3" -> navigatedPagination = findItem();
                    case "4" -> updateItem();
                    case "5" -> deleteItem();
                    case "0" -> back = true;
                    default -> System.out.println("[!] Pilihan tidak valid.");
                }
            } catch (RuntimeException e) {
                System.out.println("[!] " + e.getMessage());
            }
            if (!back && !navigatedPagination) {
                pause();
            }
        }
    }

    private void createItem() {
        System.out.print("Kode barang: ");
        String code = readLine();
        System.out.print("Nama barang: ");
        String name = readLine();
        printCategories();
        System.out.print("ID kategori (kosongkan jika belum ada): ");
        String categoryId = readLine();
        rackMenu.lihat();
        System.out.print("ID rak (kosongkan jika belum ada): ");
        String rackId = readLine();
        if (!rackId.isBlank() && !rackMenu.adaRak(rackId)) {
            System.out.println("[!] Rak tidak ditemukan. Tambahkan dulu di menu 3.");
            return;
        }
        int stock = readInt("Stok awal: ");
        int minStock = readInt("Stok minimum: ");
        System.out.print("Satuan: ");
        String unit = readLine();

        Item item = new Item(code.trim(), name.trim(), emptyToNull(categoryId), emptyToNull(rackId), stock, minStock, unit.trim());
        Item saved = itemService.createItem(item);
        System.out.println("[OK] Barang berhasil ditambahkan. ID: " + saved.getId());
    }

    private boolean listItems() {
        List<Item> items = itemService.findAll();
        return paginateItems(items, "Belum ada data barang.");
    }

    private boolean findItem() {
        System.out.print("Masukkan kode atau nama barang: ");
        String keyword = readLine();
        List<Item> results = itemService.search(keyword);
        return paginateItems(results, "Barang tidak ditemukan.");
    }

    private boolean paginateItems(List<Item> items, String emptyMessage) {
        return CliPaginator.paginate(
                items,
                CliPaginator.PAGE_SIZE,
                "barang",
                emptyMessage,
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
        int number = startNumber;
        for (Item item : items) {
            if (item.getStok() <= item.getMinStok()) {
                hasLowStock = true;
            }
            table.addRow(
                    number++,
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

    private void updateItem() {
        System.out.print("ID barang yang diubah: ");
        String id = readLine();
        Item existing = itemService.findById(id).orElseThrow(() -> new IllegalArgumentException("Barang tidak ditemukan."));
        System.out.println("Kosongkan untuk mempertahankan nilai lama.");

        String code = promptOptional("Kode [" + existing.getKodeBarang() + "]: ");
        String name = promptOptional("Nama [" + existing.getNamaBarang() + "]: ");
        String categoryId = promptOptional("Kategori [" + valueOrDash(existing.getCategoryId()) + "]: ");
        String rackId = promptOptional("Rak [" + valueOrDash(existing.getRackId()) + "]: ");
        String unit = promptOptional("Satuan [" + existing.getSatuan() + "]: ");

        Item update = new Item();
        update.setStok(existing.getStok());
        update.setMinStok(existing.getMinStok());
        if (!code.isBlank()) update.setKodeBarang(code);
        if (!name.isBlank()) update.setNamaBarang(name);
        if (!categoryId.isBlank()) update.setCategoryId(categoryId);
        if (!rackId.isBlank()) update.setRackId(rackId);
        if (!unit.isBlank()) update.setSatuan(unit);

        System.out.print("Ubah stok? (y/n): ");
        if (readLine().equalsIgnoreCase("y")) {
            update.setStok(readInt("Stok baru: "));
        }
        System.out.print("Ubah stok minimum? (y/n): ");
        if (readLine().equalsIgnoreCase("y")) {
            update.setMinStok(readInt("Stok minimum baru: "));
        }

        Item saved = itemService.updateItem(id, update);
        System.out.println("[OK] Barang berhasil diubah. ID: " + saved.getId());
    }

    private void deleteItem() {
        System.out.print("ID barang yang dihapus: ");
        String id = readLine();
        System.out.print("Yakin hapus barang ini? (y/n): ");
        if (!readLine().equalsIgnoreCase("y")) {
            System.out.println("Penghapusan dibatalkan.");
            return;
        }
        if (itemService.deleteItem(id)) {
            System.out.println("[OK] Barang berhasil dihapus.");
        } else {
            System.out.println("[!] Barang tidak ditemukan.");
        }
    }

    private void categoryCrudMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n===== MANAJEMEN KATEGORI BARANG =====");
            System.out.println("1. Tambah Kategori");
            System.out.println("2. Lihat Semua Kategori");
            System.out.println("3. Ubah Kategori");
            System.out.println("4. Hapus Kategori");
            System.out.println("0. Kembali");
            System.out.print("Pilih: ");

            try {
                switch (readLine()) {
                    case "1" -> createCategory();
                    case "2" -> listCategories();
                    case "3" -> updateCategory();
                    case "4" -> deleteCategory();
                    case "0" -> back = true;
                    default -> System.out.println("[!] Pilihan tidak valid.");
                }
            } catch (RuntimeException e) {
                System.out.println("[!] " + e.getMessage());
            }
            if (!back) {
                pause();
            }
        }
    }

    private void createCategory() {
        System.out.print("Nama kategori: ");
        Category saved = categoryService.create(new Category(readLine()));
        System.out.println("[OK] Kategori berhasil ditambahkan. ID: " + saved.getId());
    }

    private void listCategories() {
        List<Category> categories = categoryService.findAll();
        if (categories.isEmpty()) {
            System.out.println("Belum ada kategori.");
            return;
        }
        TablePrinter table = TablePrinter.of(
                new String[]{"No", "ID", "Nama Kategori"},
                new Alignment[]{Alignment.RIGHT, Alignment.LEFT, Alignment.LEFT}
        );
        int number = 1;
        for (Category category : categories) {
            table.addRow(
                    number++,
                    valueOrDash(category.getId()),
                    TablePrinter.truncate(valueOrDash(category.getNamaKategori()), 30)
            );
        }
        System.out.println();
        table.print();
    }

    private void printCategories() {
        List<Category> categories = categoryService.findAll();
        if (!categories.isEmpty()) {
            System.out.println("\nDaftar kategori:");
            TablePrinter table = TablePrinter.of(
                    new String[]{"No", "ID", "Nama Kategori"},
                    new Alignment[]{Alignment.RIGHT, Alignment.LEFT, Alignment.LEFT}
            );
            int number = 1;
            for (Category category : categories) {
                table.addRow(
                        number++,
                        valueOrDash(category.getId()),
                        TablePrinter.truncate(valueOrDash(category.getNamaKategori()), 30)
                );
            }
            table.print();
        }
    }

    private void updateCategory() {
        listCategories();
        System.out.print("ID kategori yang diubah: ");
        String id = readLine();
        Category existing = categoryService.findById(id).orElseThrow(() -> new IllegalArgumentException("Kategori tidak ditemukan."));
        System.out.print("Nama kategori baru [" + existing.getNamaKategori() + "]: ");
        String name = readLine();
        if (name.isBlank()) {
            name = existing.getNamaKategori();
        }
        Category saved = categoryService.update(id, new Category(name));
        System.out.println("[OK] Kategori berhasil diubah. ID: " + saved.getId());
    }

    private void deleteCategory() {
        listCategories();
        System.out.print("ID kategori yang dihapus: ");
        String id = readLine();
        if (!itemService.findByCategoryId(id).isEmpty()) {
            throw new IllegalStateException("Kategori masih digunakan oleh barang dan tidak dapat dihapus.");
        }
        System.out.print("Yakin hapus kategori ini? (y/n): ");
        if (!readLine().equalsIgnoreCase("y")) {
            System.out.println("Penghapusan dibatalkan.");
            return;
        }
        if (categoryService.delete(id)) {
            System.out.println("[OK] Kategori berhasil dihapus.");
        } else {
            System.out.println("[!] Kategori tidak ditemukan.");
        }
    }

    private void displayMainMenu() {
        System.out.println("\n===================================================== ");
        System.out.println("          SISTEM INVENTARIS GUDANG (CLI)             ");
        System.out.println("===================================================== ");
        System.out.println("--- [ MASTER DATA ] ---");
        System.out.println(" 1. Manajemen Master Barang (CRUD)");
        System.out.println(" 2. Manajemen Kategori Barang");
        System.out.println(" 3. Manajemen Lokasi Rak (Bin Location)");
        System.out.println(" 4. Manajemen Master Supplier (CRUD)");
        System.out.println();
        System.out.println("--- [ TRANSAKSI & STOK ] ---");
        System.out.println(" 5. Transaksi Barang Masuk (Inbound)");
        System.out.println(" 6. Transaksi Barang Keluar (Outbound)");
        System.out.println(" 7. Penyesuaian Stok (Stock Opname / Adjustment)");
        System.out.println();
        System.out.println("--- [ MONITORING & PENCARIAN ] ---");
        System.out.println(" 8. Peringatan Stok Menipis (Low Stock Alert)");
        System.out.println(" 9. Peringatan Stok Habis (Out of Stock Alert)");
        System.out.println("10. Pencarian Barang (Search)");
        System.out.println();
        System.out.println(" 0. Keluar Aplikasi");
        System.out.println("===================================================== ");
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(readLine());
            } catch (NumberFormatException e) {
                System.out.println("[!] Masukkan angka bulat yang valid.");
            }
        }
    }

    private String promptOptional(String prompt) {
        System.out.print(prompt);
        return readLine();
    }

    private String readLine() {
        try {
            return scanner.nextLine().trim();
        } catch (RuntimeException e) {
            return "";
        }
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private void pause() {
        System.out.print("\nTekan [ENTER] untuk kembali...");
        scanner.nextLine();
    }
}
