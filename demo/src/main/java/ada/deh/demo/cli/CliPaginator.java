package ada.deh.demo.cli;

import java.io.PrintStream;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Consumer;

/**
 * Helper modular untuk membagi daftar data per halaman (pagination)
 * dan menangani navigasi interaktif di terminal CLI.
 */
public final class CliPaginator {

    /**
     * Jumlah data default per halaman. Mudah diubah (misalnya ke 10) jika diperlukan.
     */
    public static final int PAGE_SIZE = 20;

    private CliPaginator() {
    }

    /**
     * Representasi satu halaman data beserta metadata indeks dan posisi halaman.
     */
    public record Page<T>(
            List<T> items,
            int currentPage,
            int totalPages,
            int pageSize,
            int totalItems,
            int startIndex,
            int endIndex
    ) {
        public Page {
            items = items == null ? List.of() : List.copyOf(items);
        }

        /**
         * Nomor urut 1-based item pertama pada halaman ini (0 jika kosong).
         */
        public int startItemNumber() {
            return items.isEmpty() ? 0 : startIndex + 1;
        }

        /**
         * Nomor urut 1-based item terakhir pada halaman ini (0 jika kosong).
         */
        public int endItemNumber() {
            return items.isEmpty() ? 0 : endIndex;
        }

        public boolean hasNext() {
            return totalPages > 0 && currentPage < totalPages;
        }

        public boolean hasPrevious() {
            return currentPage > 1;
        }

        public boolean isEmpty() {
            return items.isEmpty();
        }

        public boolean isSinglePage() {
            return totalPages <= 1;
        }
    }

    /**
     * Menghitung total halaman dari jumlah data dan ukuran halaman.
     */
    public static int calculateTotalPages(int totalItems, int pageSize) {
        validatePageSize(pageSize);
        if (totalItems < 0) {
            throw new IllegalArgumentException("Jumlah data tidak boleh negatif.");
        }
        if (totalItems == 0) {
            return 0;
        }
        return (totalItems - 1) / pageSize + 1;
    }

    /**
     * Mengambil potongan data untuk halaman tertentu (1-based) menggunakan {@link #PAGE_SIZE}.
     */
    public static <T> Page<T> getPage(List<T> allItems, int pageNumber) {
        return getPage(allItems, pageNumber, PAGE_SIZE);
    }

    /**
     * Mengambil potongan data untuk halaman tertentu (1-based) dengan ukuran halaman kustom.
     */
    public static <T> Page<T> getPage(List<T> allItems, int pageNumber, int pageSize) {
        validatePageSize(pageSize);
        if (allItems == null || allItems.isEmpty()) {
            return new Page<>(List.of(), 0, 0, pageSize, 0, 0, 0);
        }

        int totalItems = allItems.size();
        int totalPages = calculateTotalPages(totalItems, pageSize);
        if (pageNumber < 1 || pageNumber > totalPages) {
            throw new IllegalArgumentException(
                    "Nomor halaman harus antara 1 dan " + totalPages + ".");
        }

        int startIndex = (pageNumber - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalItems);
        List<T> slice = allItems.subList(startIndex, endIndex);
        return new Page<>(slice, pageNumber, totalPages, pageSize, totalItems, startIndex, endIndex);
    }

    /**
     * Memformat ringkasan halaman dan rentang data, misalnya:
     * {@code Halaman 1 dari 5 (Menampilkan 1-20 dari 100 barang)}
     */
    public static String formatPageInfo(Page<?> page, String itemLabel) {
        String label = (itemLabel == null || itemLabel.isBlank()) ? "data" : itemLabel.trim();
        if (page == null || page.isEmpty()) {
            return "Halaman 0 dari 0 (Menampilkan 0 dari 0 " + label + ")";
        }
        return String.format(
                "Halaman %d dari %d (Menampilkan %d-%d dari %d %s)",
                page.currentPage(),
                page.totalPages(),
                page.startItemNumber(),
                page.endItemNumber(),
                page.totalItems(),
                label
        );
    }

    /**
     * Menjalankan tampilan pagination di terminal menggunakan {@link #PAGE_SIZE} dan {@code System.out}.
     *
     * @return {@code true} jika pengguna masuk ke navigasi multi-halaman dan keluar melalui 0/Q,
     *         {@code false} jika data kosong atau hanya 1 halaman (tidak memaksa navigasi next/prev).
     */
    public static <T> boolean paginate(
            List<T> allItems,
            String itemLabel,
            String emptyMessage,
            Scanner scanner,
            Consumer<Page<T>> pageRenderer
    ) {
        return paginate(allItems, PAGE_SIZE, itemLabel, emptyMessage, scanner, System.out, pageRenderer);
    }

    /**
     * Menjalankan tampilan pagination di terminal dengan ukuran halaman kustom dan {@code System.out}.
     */
    public static <T> boolean paginate(
            List<T> allItems,
            int pageSize,
            String itemLabel,
            String emptyMessage,
            Scanner scanner,
            Consumer<Page<T>> pageRenderer
    ) {
        return paginate(allItems, pageSize, itemLabel, emptyMessage, scanner, System.out, pageRenderer);
    }

    /**
     * Menjalankan tampilan pagination interaktif dengan output stream yang dapat dikustomisasi
     * (memudahkan pengujian unit).
     */
    public static <T> boolean paginate(
            List<T> allItems,
            int pageSize,
            String itemLabel,
            String emptyMessage,
            Scanner scanner,
            PrintStream out,
            Consumer<Page<T>> pageRenderer
    ) {
        validatePageSize(pageSize);
        if (out == null) {
            throw new IllegalArgumentException("Output stream tidak boleh null.");
        }
        if (pageRenderer == null) {
            throw new IllegalArgumentException("Page renderer tidak boleh null.");
        }

        if (allItems == null || allItems.isEmpty()) {
            String message = (emptyMessage == null || emptyMessage.isBlank())
                    ? "Belum ada data."
                    : emptyMessage;
            out.println(message);
            return false;
        }

        int totalPages = calculateTotalPages(allItems.size(), pageSize);
        if (totalPages == 1) {
            Page<T> singlePage = getPage(allItems, 1, pageSize);
            pageRenderer.accept(singlePage);
            out.println(formatPageInfo(singlePage, itemLabel));
            return false;
        }

        int currentPage = 1;
        boolean needsRender = true;

        while (true) {
            if (needsRender) {
                Page<T> page = getPage(allItems, currentPage, pageSize);
                pageRenderer.accept(page);
                out.println(formatPageInfo(page, itemLabel));
                out.printf("Navigasi: [N] Next | [P] Prev | [1-%d] Lompat Halaman | [0/Q] Kembali%n", totalPages);
                needsRender = false;
            }

            out.print("Pilih navigasi: ");
            String input = readNavigationInput(scanner);
            if (input == null) {
                return true;
            }

            if (input.equals("0") || input.equalsIgnoreCase("Q")) {
                return true;
            }

            if (input.equalsIgnoreCase("N") || input.equalsIgnoreCase("NEXT")) {
                if (currentPage < totalPages) {
                    currentPage++;
                    needsRender = true;
                } else {
                    out.printf("[!] Sudah berada di halaman terakhir (halaman %d dari %d).%n", currentPage, totalPages);
                }
                continue;
            }

            if (input.equalsIgnoreCase("P") || input.equalsIgnoreCase("PREV")) {
                if (currentPage > 1) {
                    currentPage--;
                    needsRender = true;
                } else {
                    out.printf("[!] Sudah berada di halaman pertama (halaman 1 dari %d).%n", totalPages);
                }
                continue;
            }

            if (input.matches("-?\\d+")) {
                try {
                    int targetPage = Integer.parseInt(input);
                    if (targetPage >= 1 && targetPage <= totalPages) {
                        if (targetPage == currentPage) {
                            out.printf("[!] Anda sudah berada di halaman %d.%n", currentPage);
                        } else {
                            currentPage = targetPage;
                            needsRender = true;
                        }
                    } else {
                        out.printf("[!] Nomor halaman tidak valid. Masukkan angka 1 sampai %d.%n", totalPages);
                    }
                } catch (NumberFormatException e) {
                    out.printf("[!] Nomor halaman tidak valid. Masukkan angka 1 sampai %d.%n", totalPages);
                }
                continue;
            }

            out.printf("[!] Input tidak valid. Gunakan N (Next), P (Prev), angka 1-%d, atau 0/Q (Kembali).%n", totalPages);
        }
    }

    private static void validatePageSize(int pageSize) {
        if (pageSize <= 0) {
            throw new IllegalArgumentException("Ukuran halaman harus lebih dari 0.");
        }
    }

    private static String readNavigationInput(Scanner scanner) {
        if (scanner == null) {
            return null;
        }
        try {
            if (!scanner.hasNextLine()) {
                return null;
            }
            return scanner.nextLine().trim();
        } catch (NoSuchElementException | IllegalStateException e) {
            return null;
        }
    }
}
