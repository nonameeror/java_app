package ada.deh.demo.cli;

import ada.deh.demo.cli.TablePrinter.Alignment;
import ada.deh.demo.model.Item;
import ada.deh.demo.model.StockAdjustmentTransaction;
import ada.deh.demo.service.ItemService;
import ada.deh.demo.service.StockAdjustmentService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
@Profile("!test")
public class StockAdjustmentMenu {

    private final StockAdjustmentService stockAdjustmentService;
    private final ItemService itemService;

    public StockAdjustmentMenu(StockAdjustmentService stockAdjustmentService, ItemService itemService) {
        this.stockAdjustmentService = stockAdjustmentService;
        this.itemService = itemService;
    }

    public void show(Scanner scanner) {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n===== PENYESUAIAN STOK (STOCK OPNAME / ADJUSTMENT) =====");
            System.out.println("1. Lakukan Penyesuaian Stok");
            System.out.println("2. Lihat Semua Riwayat Penyesuaian");
            System.out.println("3. Lihat Riwayat per Barang");
            System.out.println("0. Kembali");
            System.out.print("Pilih: ");

            try {
                switch (readLine(scanner)) {
                    case "1" -> sesuaikanStok(scanner);
                    case "2" -> tampilkanRiwayat(stockAdjustmentService.findAll());
                    case "3" -> lihatRiwayatPerBarang(scanner);
                    case "0" -> kembali = true;
                    default -> System.out.println("[!] Pilihan tidak valid.");
                }
            } catch (RuntimeException e) {
                System.out.println("[!] " + e.getMessage());
            }

            if (!kembali) {
                pause(scanner);
            }
        }
    }

    private void sesuaikanStok(Scanner scanner) {
        List<Item> items = itemService.findAll();
        if (items.isEmpty()) {
            System.out.println("Belum ada data barang. Tambahkan barang dulu di menu 1.");
            return;
        }

        System.out.println("\nDaftar Barang:");
        TablePrinter itemTable = TablePrinter.of(
                new String[]{"No", "ID", "Kode", "Nama", "Stok Sistem", "Min", "Satuan"},
                new Alignment[]{
                        Alignment.RIGHT, Alignment.LEFT, Alignment.LEFT, Alignment.LEFT,
                        Alignment.RIGHT, Alignment.RIGHT, Alignment.LEFT
                }
        );
        int no = 1;
        for (Item item : items) {
            itemTable.addRow(
                    no++,
                    valueOrDash(item.getId()),
                    valueOrDash(item.getKodeBarang()),
                    TablePrinter.truncate(valueOrDash(item.getNamaBarang()), TablePrinter.DEFAULT_MAX_NAME_LENGTH),
                    TablePrinter.formatStock(item.getStok(), item.getMinStok()),
                    item.getMinStok(),
                    valueOrDash(item.getSatuan())
            );
        }
        itemTable.print();

        System.out.print("ID barang yang disesuaikan: ");
        String itemId = readLine(scanner);
        int stokFisik = readNonNegativeInt(scanner, "Stok fisik aktual (hasil opname): ");
        System.out.print("Alasan penyesuaian (opsional, mis. Rusak/Hilang/Koreksi): ");
        String alasan = readLine(scanner);
        System.out.print("Keterangan (opsional): ");
        String keterangan = readLine(scanner);

        StockAdjustmentTransaction saved =
                stockAdjustmentService.sesuaikanStok(itemId, stokFisik, alasan, keterangan);
        int selisih = saved.hitungPerubahanStok();
        String tandaSelisih = selisih > 0 ? "+" + selisih : String.valueOf(selisih);
        System.out.printf("[OK] Penyesuaian stok berhasil dicatat. ID: %s | %s (%s) | Selisih: %s | Stok: %d -> %d%n",
                saved.getId(), saved.getKodeBarang(), saved.getNamaBarang(),
                tandaSelisih, saved.getStokSebelum(), saved.getStokSesudah());
    }

    private void lihatRiwayatPerBarang(Scanner scanner) {
        System.out.print("ID barang: ");
        String itemId = readLine(scanner);
        if (itemId.isBlank()) {
            System.out.println("[!] ID barang wajib diisi.");
            return;
        }
        tampilkanRiwayat(stockAdjustmentService.findByItemId(itemId));
    }

    private void tampilkanRiwayat(List<StockAdjustmentTransaction> list) {
        if (list.isEmpty()) {
            System.out.println("Belum ada riwayat penyesuaian stok.");
            return;
        }
        TablePrinter table = TablePrinter.of(
                new String[]{"No", "ID Tx", "Waktu", "Kode", "Nama Barang", "Selisih", "Stok (Awal->Akhir)", "Alasan", "Keterangan"},
                new Alignment[]{
                        Alignment.RIGHT, Alignment.LEFT, Alignment.LEFT, Alignment.LEFT, Alignment.LEFT,
                        Alignment.RIGHT, Alignment.RIGHT, Alignment.LEFT, Alignment.LEFT
                }
        );
        int no = 1;
        for (StockAdjustmentTransaction tx : list) {
            int selisih = tx.hitungPerubahanStok();
            String tandaSelisih = selisih > 0 ? "+" + selisih : String.valueOf(selisih);
            table.addRow(
                    no++,
                    valueOrDash(tx.getId()),
                    valueOrDash(tx.getCreatedAt()),
                    valueOrDash(tx.getKodeBarang()),
                    TablePrinter.truncate(valueOrDash(tx.getNamaBarang()), TablePrinter.DEFAULT_MAX_NAME_LENGTH),
                    tandaSelisih,
                    tx.getStokSebelum() + "->" + tx.getStokSesudah(),
                    TablePrinter.truncate(valueOrDash(tx.getAlasan()), TablePrinter.DEFAULT_MAX_NAME_LENGTH),
                    TablePrinter.truncate(valueOrDash(tx.getKeterangan()), TablePrinter.DEFAULT_MAX_NAME_LENGTH)
            );
        }
        System.out.println();
        table.print();
    }

    private int readNonNegativeInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = readLine(scanner);
            try {
                int value = Integer.parseInt(raw);
                if (value < 0) {
                    System.out.println("[!] Stok fisik tidak boleh kurang dari 0.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("[!] Masukkan angka bulat yang valid.");
            }
        }
    }

    private String readLine(Scanner scanner) {
        try {
            return scanner.nextLine().trim();
        } catch (RuntimeException e) {
            return "";
        }
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private void pause(Scanner scanner) {
        System.out.print("\nTekan [ENTER] untuk kembali...");
        readLine(scanner);
    }
}
