package ada.deh.demo.cli;

import ada.deh.demo.cli.TablePrinter.Alignment;
import ada.deh.demo.model.Supplier;
import ada.deh.demo.service.SupplierService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
@Profile("!test")
public class SupplierMenu {

    private final SupplierService supplierService;

    public SupplierMenu(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    public void show(Scanner scanner) {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n===== MANAJEMEN MASTER SUPPLIER =====");
            System.out.println("1. Tambah Supplier");
            System.out.println("2. Lihat Semua Supplier");
            System.out.println("3. Cari Supplier");
            System.out.println("4. Ubah Supplier");
            System.out.println("5. Hapus Supplier");
            System.out.println("0. Kembali");
            System.out.print("Pilih: ");

            try {
                switch (readLine(scanner)) {
                    case "1" -> tambahSupplier(scanner);
                    case "2" -> lihatSemuaSupplier();
                    case "3" -> cariSupplier(scanner);
                    case "4" -> ubahSupplier(scanner);
                    case "5" -> hapusSupplier(scanner);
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

    public void lihatSemuaSupplier() {
        List<Supplier> suppliers = supplierService.findAll();
        if (suppliers.isEmpty()) {
            System.out.println("Belum ada data supplier.");
            return;
        }
        printSupplierTable(suppliers);
    }

    private void tambahSupplier(Scanner scanner) {
        System.out.print("Kode supplier (contoh SUP-001): ");
        String kode = readLine(scanner);
        System.out.print("Nama supplier: ");
        String nama = readLine(scanner);
        System.out.print("Kontak/Telepon (opsional): ");
        String kontak = readLine(scanner);
        System.out.print("Alamat (opsional): ");
        String alamat = readLine(scanner);

        Supplier saved = supplierService.create(new Supplier(kode, nama, kontak, alamat));
        System.out.println("[OK] Supplier berhasil ditambahkan. ID: " + saved.getId());
    }

    private void cariSupplier(Scanner scanner) {
        System.out.print("Masukkan kode, nama, kontak, atau alamat supplier: ");
        String keyword = readLine(scanner);
        List<Supplier> results = supplierService.search(keyword);
        if (results.isEmpty()) {
            System.out.println("Supplier tidak ditemukan.");
            return;
        }
        printSupplierTable(results);
    }

    private void printSupplierTable(List<Supplier> suppliers) {
        TablePrinter table = TablePrinter.of(
                new String[]{"No", "ID", "Kode", "Nama Supplier", "Kontak", "Alamat"},
                new Alignment[]{
                        Alignment.RIGHT, Alignment.LEFT, Alignment.LEFT,
                        Alignment.LEFT, Alignment.LEFT, Alignment.LEFT
                }
        );
        int no = 1;
        for (Supplier supplier : suppliers) {
            table.addRow(
                    no++,
                    valueOrDash(supplier.getId()),
                    valueOrDash(supplier.getKodeSupplier()),
                    TablePrinter.truncate(valueOrDash(supplier.getNamaSupplier()), TablePrinter.DEFAULT_MAX_NAME_LENGTH),
                    valueOrDash(supplier.getKontak()),
                    TablePrinter.truncate(valueOrDash(supplier.getAlamat()), 30)
            );
        }
        System.out.println();
        table.print();
    }

    private void ubahSupplier(Scanner scanner) {
        lihatSemuaSupplier();
        System.out.print("ID supplier yang diubah: ");
        String id = readLine(scanner);
        Supplier existing = supplierService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Supplier tidak ditemukan."));

        System.out.println("Kosongkan untuk mempertahankan nilai lama.");
        String kode = promptOptional(scanner, "Kode [" + valueOrDash(existing.getKodeSupplier()) + "]: ");
        String nama = promptOptional(scanner, "Nama [" + valueOrDash(existing.getNamaSupplier()) + "]: ");
        String kontak = promptOptional(scanner, "Kontak [" + valueOrDash(existing.getKontak()) + "]: ");
        String alamat = promptOptional(scanner, "Alamat [" + valueOrDash(existing.getAlamat()) + "]: ");

        Supplier updated = new Supplier(
                kode.isBlank() ? existing.getKodeSupplier() : kode,
                nama.isBlank() ? existing.getNamaSupplier() : nama,
                kontak.isBlank() ? existing.getKontak() : kontak,
                alamat.isBlank() ? existing.getAlamat() : alamat
        );

        Supplier saved = supplierService.update(id, updated);
        System.out.println("[OK] Supplier berhasil diubah. ID: " + saved.getId());
    }

    private void hapusSupplier(Scanner scanner) {
        lihatSemuaSupplier();
        System.out.print("ID supplier yang dihapus: ");
        String id = readLine(scanner);
        if (supplierService.findById(id).isEmpty()) {
            System.out.println("[!] Supplier tidak ditemukan.");
            return;
        }
        System.out.print("Yakin hapus supplier ini? (y/n): ");
        if (!readLine(scanner).equalsIgnoreCase("y")) {
            System.out.println("Penghapusan dibatalkan.");
            return;
        }
        if (supplierService.delete(id)) {
            System.out.println("[OK] Supplier berhasil dihapus.");
        } else {
            System.out.println("[!] Supplier tidak ditemukan.");
        }
    }

    private String promptOptional(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return readLine(scanner);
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
