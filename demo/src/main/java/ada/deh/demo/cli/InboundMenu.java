package ada.deh.demo.cli;

import ada.deh.demo.cli.TablePrinter.Alignment;
import ada.deh.demo.model.InboundTransaction;
import ada.deh.demo.model.Item;
import ada.deh.demo.model.Supplier;
import ada.deh.demo.service.InboundTransactionService;
import ada.deh.demo.service.ItemService;
import ada.deh.demo.service.SupplierService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
@Profile("!test")
public class InboundMenu {

    private final InboundTransactionService inboundTransactionService;
    private final ItemService itemService;
    private final SupplierService supplierService;

    public InboundMenu(InboundTransactionService inboundTransactionService,
                       ItemService itemService,
                       SupplierService supplierService) {
        this.inboundTransactionService = inboundTransactionService;
        this.itemService = itemService;
        this.supplierService = supplierService;
    }

    public void show(Scanner scanner) {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n===== TRANSAKSI BARANG MASUK (INBOUND) =====");
            System.out.println("1. Catat Barang Masuk");
            System.out.println("2. Lihat Semua Riwayat Barang Masuk");
            System.out.println("3. Lihat Riwayat per Barang");
            System.out.println("0. Kembali");
            System.out.print("Pilih: ");

            try {
                switch (readLine(scanner)) {
                    case "1" -> catatInbound(scanner);
                    case "2" -> lihatSemuaRiwayat();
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

    private void catatInbound(Scanner scanner) {
        List<Item> items = itemService.findAll();
        if (items.isEmpty()) {
            System.out.println("Belum ada data barang. Tambahkan barang dulu di menu 1.");
            return;
        }

        System.out.println("\nDaftar Barang:");
        TablePrinter itemTable = TablePrinter.of(
                new String[]{"No", "ID", "Kode", "Nama", "Stok", "Min", "Satuan"},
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

        System.out.print("ID barang masuk: ");
        String itemId = readLine(scanner);
        int jumlah = readPositiveInt(scanner, "Jumlah barang masuk: ");
        String supplier = pilihSupplier(scanner);
        System.out.print("Keterangan (opsional): ");
        String keterangan = readLine(scanner);

        InboundTransaction saved = inboundTransactionService.catatBarangMasuk(itemId, jumlah, supplier, keterangan);
        System.out.printf("[OK] Transaksi masuk berhasil dicatat. ID: %s | %s (%s) | +%d | Stok: %d -> %d%n",
                saved.getId(), saved.getKodeBarang(), saved.getNamaBarang(),
                saved.getJumlah(), saved.getStokSebelum(), saved.getStokSesudah());
    }

    private String pilihSupplier(Scanner scanner) {
        List<Supplier> suppliers = supplierService.findAll();
        if (!suppliers.isEmpty()) {
            System.out.println("\nDaftar Supplier:");
            TablePrinter supplierTable = TablePrinter.of(
                    new String[]{"No", "ID", "Kode", "Nama Supplier", "Kontak"},
                    new Alignment[]{Alignment.RIGHT, Alignment.LEFT, Alignment.LEFT, Alignment.LEFT, Alignment.LEFT}
            );
            int no = 1;
            for (Supplier supplier : suppliers) {
                supplierTable.addRow(
                        no++,
                        valueOrDash(supplier.getId()),
                        valueOrDash(supplier.getKodeSupplier()),
                        TablePrinter.truncate(valueOrDash(supplier.getNamaSupplier()), TablePrinter.DEFAULT_MAX_NAME_LENGTH),
                        valueOrDash(supplier.getKontak())
                );
            }
            supplierTable.print();
            System.out.print("ID/Kode/Nama supplier (opsional): ");
        } else {
            System.out.print("Supplier (opsional): ");
        }

        String input = readLine(scanner);
        if (input.isBlank()) {
            return "";
        }

        Optional<Supplier> selected = supplierService.findById(input)
                .or(() -> supplierService.findByCode(input));
        if (selected.isPresent()) {
            Supplier supplier = selected.get();
            return supplier.getKodeSupplier() + " - " + supplier.getNamaSupplier();
        }
        return input;
    }

    private void lihatSemuaRiwayat() {
        List<InboundTransaction> list = inboundTransactionService.findAll();
        tampilkanRiwayat(list);
    }

    private void lihatRiwayatPerBarang(Scanner scanner) {
        System.out.print("ID barang: ");
        String itemId = readLine(scanner);
        if (itemId.isBlank()) {
            System.out.println("[!] ID barang wajib diisi.");
            return;
        }
        List<InboundTransaction> list = inboundTransactionService.findByItemId(itemId);
        tampilkanRiwayat(list);
    }

    private void tampilkanRiwayat(List<InboundTransaction> list) {
        if (list.isEmpty()) {
            System.out.println("Belum ada riwayat transaksi barang masuk.");
            return;
        }
        TablePrinter table = TablePrinter.of(
                new String[]{"No", "ID Tx", "Waktu", "Kode", "Nama Barang", "Masuk", "Stok (Awal->Akhir)", "Supplier", "Keterangan"},
                new Alignment[]{
                        Alignment.RIGHT, Alignment.LEFT, Alignment.LEFT, Alignment.LEFT, Alignment.LEFT,
                        Alignment.RIGHT, Alignment.RIGHT, Alignment.LEFT, Alignment.LEFT
                }
        );
        int no = 1;
        for (InboundTransaction tx : list) {
            table.addRow(
                    no++,
                    valueOrDash(tx.getId()),
                    valueOrDash(tx.getCreatedAt()),
                    valueOrDash(tx.getKodeBarang()),
                    TablePrinter.truncate(valueOrDash(tx.getNamaBarang()), TablePrinter.DEFAULT_MAX_NAME_LENGTH),
                    "+" + tx.getJumlah(),
                    tx.getStokSebelum() + "->" + tx.getStokSesudah(),
                    TablePrinter.truncate(valueOrDash(tx.getSupplier()), TablePrinter.DEFAULT_MAX_NAME_LENGTH),
                    TablePrinter.truncate(valueOrDash(tx.getKeterangan()), TablePrinter.DEFAULT_MAX_NAME_LENGTH)
            );
        }
        System.out.println();
        table.print();
    }

    private int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = readLine(scanner);
            try {
                int value = Integer.parseInt(raw);
                if (value <= 0) {
                    System.out.println("[!] Jumlah harus lebih dari 0.");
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
