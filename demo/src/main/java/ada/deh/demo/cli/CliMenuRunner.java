package ada.deh.demo.cli;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
@Profile("!test")
public class CliMenuRunner implements CommandLineRunner {

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void run(String... args) {
        boolean running = true;

        while (running) {
            displayMainMenu();
            System.out.print("Pilih menu [0-9]: ");
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1" -> handleMenuPlaceholder("1. Manajemen Master Barang (CRUD)");
                case "2" -> handleMenuPlaceholder("2. Manajemen Kategori Barang");
                case "3" -> handleMenuPlaceholder("3. Manajemen Lokasi Rak (Bin Location)");
                case "4" -> handleMenuPlaceholder("4. Transaksi Barang Masuk (Inbound)");
                case "5" -> handleMenuPlaceholder("5. Transaksi Barang Keluar (Outbound)");
                case "6" -> handleMenuPlaceholder("6. Penyesuaian Stok (Stock Opname / Adjustment)");
                case "7" -> handleMenuPlaceholder("7. Peringatan Stok Menipis (Low Stock Alert)");
                case "8" -> handleMenuPlaceholder("8. Peringatan Stok Habis (Out of Stock Alert)");
                case "9" -> handleMenuPlaceholder("9. Pencarian Barang (Search)");
                case "0" -> {
                    System.out.println("\n=====================================================");
                    System.out.println("  Terima kasih telah menggunakan sistem inventaris.  ");
                    System.out.println("  Sampai jumpa!                                      ");
                    System.out.println("=====================================================");
                    running = false;
                }
                default -> {
                    System.out.println("\n[!] Pilihan tidak valid. Silakan masukkan angka 0 - 9.");
                    pause();
                }
            }
        }
    }

    private void displayMainMenu() {
        System.out.println("\n=====================================================");
        System.out.println("          SISTEM INVENTARIS GUDANG (CLI)             ");
        System.out.println("=====================================================");
        System.out.println("--- [ MASTER DATA ] ---");
        System.out.println(" 1. Manajemen Master Barang (CRUD)");
        System.out.println(" 2. Manajemen Kategori Barang");
        System.out.println(" 3. Manajemen Lokasi Rak (Bin Location)");
        System.out.println();
        System.out.println("--- [ TRANSAKSI & STOK ] ---");
        System.out.println(" 4. Transaksi Barang Masuk (Inbound)");
        System.out.println(" 5. Transaksi Barang Keluar (Outbound)");
        System.out.println(" 6. Penyesuaian Stok (Stock Opname / Adjustment)");
        System.out.println();
        System.out.println("--- [ MONITORING & PENCARIAN ] ---");
        System.out.println(" 7. Peringatan Stok Menipis (Low Stock Alert)");
        System.out.println(" 8. Peringatan Stok Habis (Out of Stock Alert)");
        System.out.println(" 9. Pencarian Barang (Search)");
        System.out.println();
        System.out.println(" 0. Keluar Aplikasi");
        System.out.println("=====================================================");
    }

    private void handleMenuPlaceholder(String menuTitle) {
        System.out.println("\n-----------------------------------------------------");
        System.out.println(">>> [MENU DIPILIH] " + menuTitle);
        System.out.println("Status: Menu berhasil dipilih (Menunggu implementasi aksi).");
        System.out.println("-----------------------------------------------------");
        pause();
    }

    private void pause() {
        System.out.print("Tekan [ENTER] untuk kembali ke menu utama...");
        try {
            scanner.nextLine();
        } catch (Exception ignored) {
        }
    }
}
