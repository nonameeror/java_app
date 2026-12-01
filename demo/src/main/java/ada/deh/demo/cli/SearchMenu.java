package ada.deh.demo.cli;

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

    public void show(Scanner scanner) {
        System.out.println("\n===== PENCARIAN BARANG =====");
        System.out.print("Masukkan kata kunci (kode atau nama barang): ");
        String keyword = scanner.nextLine().trim();
        List<Item> results = itemService.search(keyword);

        if (results.isEmpty()) {
            System.out.println("Barang tidak ditemukan.");
            return;
        }

        System.out.println("id | kode | nama | stok | min | kategori | rak");
        results.forEach(item -> System.out.printf("%s | %s | %s | %d | %d | %s | %s%n",
                item.getId(), item.getKodeBarang(), item.getNamaBarang(), item.getStok(), item.getMinStok(),
                valueOrDash(item.getCategoryId()), valueOrDash(item.getRackId())));
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
