package ada.deh.demo.cli;

import ada.deh.demo.cli.TablePrinter.Alignment;
import ada.deh.demo.model.Rack;
import ada.deh.demo.repository.JsonRackRepository;
import ada.deh.demo.service.ItemService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
@Profile("!test")
public class RackMenu {

    private final JsonRackRepository rackRepository;
    private final ItemService itemService;

    public RackMenu(JsonRackRepository rackRepository, ItemService itemService) {
        this.rackRepository = rackRepository;
        this.itemService = itemService;
    }

    public void show(Scanner scanner) {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n===== MENU RAK =====");
            System.out.println("1. Tambah Rak");
            System.out.println("2. Lihat Rak");
            System.out.println("3. Hapus Rak");
            System.out.println("0. Kembali");
            System.out.print("Pilih: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> tambah(scanner);
                case "2" -> lihat();
                case "3" -> hapus(scanner);
                case "0" -> kembali = true;
                default -> System.out.println("[!] Pilihan tidak valid.");
            }
        }
    }

    // Dipakai menu barang untuk mengecek apakah rak ada.
    public boolean adaRak(String id) {
        return rackRepository.existsById(id);
    }

    public void lihat() {
        List<Rack> daftar = rackRepository.findAll();
        if (daftar.isEmpty()) {
            System.out.println("Belum ada rak.");
            return;
        }
        TablePrinter table = TablePrinter.of(
                new String[]{"No", "ID", "Kode Rak", "Keterangan"},
                new Alignment[]{Alignment.RIGHT, Alignment.LEFT, Alignment.LEFT, Alignment.LEFT}
        );
        int no = 1;
        for (Rack rak : daftar) {
            table.addRow(
                    no++,
                    TablePrinter.valueOrDash(rak.getId()),
                    TablePrinter.valueOrDash(rak.getKodeRak()),
                    TablePrinter.truncate(TablePrinter.valueOrDash(rak.getKeterangan()), 30)
            );
        }
        System.out.println();
        table.print();
    }

    private void tambah(Scanner scanner) {
        System.out.print("Kode rak (contoh A-01): ");
        String kode = scanner.nextLine().trim();
        if (kode.isEmpty()) {
            System.out.println("[!] Kode rak wajib diisi.");
            return;
        }
        // Kode rak tidak boleh kembar
        boolean kembar = rackRepository.findAll().stream()
                .anyMatch(r -> r.getKodeRak().equalsIgnoreCase(kode));
        if (kembar) {
            System.out.println("[!] Kode rak sudah ada.");
            return;
        }
        System.out.print("Keterangan: ");
        String keterangan = scanner.nextLine().trim();

        Rack baru = rackRepository.save(new Rack(kode, keterangan));
        System.out.println("[OK] Rak ditambahkan. ID: " + baru.getId());
    }

    private void hapus(Scanner scanner) {
        lihat();
        System.out.print("ID rak yang dihapus: ");
        String id = scanner.nextLine().trim();

        // Rak yang masih dipakai barang tidak boleh dihapus
        boolean dipakai = itemService.findAll().stream()
                .anyMatch(item -> id.equals(item.getRackId()));
        if (dipakai) {
            System.out.println("[!] Rak masih dipakai barang, tidak bisa dihapus.");
            return;
        }
        System.out.println(rackRepository.deleteById(id) ? "[OK] Rak dihapus." : "[!] Rak tidak ditemukan.");
    }
}