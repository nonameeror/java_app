package ada.deh.demo;

import ada.deh.demo.cli.CliPaginator;
import ada.deh.demo.cli.CliPaginator.Page;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CliPaginatorTests {

    @Test
    void defaultPageSizeIsTwenty() {
        assertEquals(20, CliPaginator.PAGE_SIZE);
    }

    @Test
    void calculatesTotalPagesCorrectly() {
        assertEquals(0, CliPaginator.calculateTotalPages(0, 20));
        assertEquals(1, CliPaginator.calculateTotalPages(1, 20));
        assertEquals(1, CliPaginator.calculateTotalPages(20, 20));
        assertEquals(2, CliPaginator.calculateTotalPages(21, 20));
        assertEquals(3, CliPaginator.calculateTotalPages(45, 20));
        assertEquals(5, CliPaginator.calculateTotalPages(100, 20));
        assertEquals(10, CliPaginator.calculateTotalPages(100, 10));

        assertThrows(IllegalArgumentException.class, () -> CliPaginator.calculateTotalPages(10, 0));
        assertThrows(IllegalArgumentException.class, () -> CliPaginator.calculateTotalPages(10, -5));
        assertThrows(IllegalArgumentException.class, () -> CliPaginator.calculateTotalPages(-1, 20));
    }

    @Test
    void slicesPagesWithAccurateStartAndEndIndices() {
        List<String> items = IntStream.rangeClosed(1, 100)
                .mapToObj(i -> "Barang-" + i)
                .toList();

        Page<String> firstPage = CliPaginator.getPage(items, 1);
        assertEquals(1, firstPage.currentPage());
        assertEquals(5, firstPage.totalPages());
        assertEquals(100, firstPage.totalItems());
        assertEquals(0, firstPage.startIndex());
        assertEquals(20, firstPage.endIndex());
        assertEquals(1, firstPage.startItemNumber());
        assertEquals(20, firstPage.endItemNumber());
        assertEquals(20, firstPage.items().size());
        assertEquals("Barang-1", firstPage.items().getFirst());
        assertEquals("Barang-20", firstPage.items().getLast());
        assertFalse(firstPage.hasPrevious());
        assertTrue(firstPage.hasNext());
        assertEquals("Halaman 1 dari 5 (Menampilkan 1-20 dari 100 barang)",
                CliPaginator.formatPageInfo(firstPage, "barang"));

        Page<String> secondPage = CliPaginator.getPage(items, 2);
        assertEquals(20, secondPage.startIndex());
        assertEquals(40, secondPage.endIndex());
        assertEquals(21, secondPage.startItemNumber());
        assertEquals(40, secondPage.endItemNumber());
        assertEquals("Barang-21", secondPage.items().getFirst());
        assertEquals("Barang-40", secondPage.items().getLast());
        assertTrue(secondPage.hasPrevious());
        assertTrue(secondPage.hasNext());

        Page<String> lastPage = CliPaginator.getPage(items, 5);
        assertEquals(80, lastPage.startIndex());
        assertEquals(100, lastPage.endIndex());
        assertEquals(81, lastPage.startItemNumber());
        assertEquals(100, lastPage.endItemNumber());
        assertEquals("Barang-81", lastPage.items().getFirst());
        assertEquals("Barang-100", lastPage.items().getLast());
        assertTrue(lastPage.hasPrevious());
        assertFalse(lastPage.hasNext());
    }

    @Test
    void slicesPartialLastPageCorrectly() {
        List<String> items = IntStream.rangeClosed(1, 45)
                .mapToObj(i -> "Barang-" + i)
                .toList();

        Page<String> lastPage = CliPaginator.getPage(items, 3, 20);
        assertEquals(3, lastPage.currentPage());
        assertEquals(3, lastPage.totalPages());
        assertEquals(40, lastPage.startIndex());
        assertEquals(45, lastPage.endIndex());
        assertEquals(41, lastPage.startItemNumber());
        assertEquals(45, lastPage.endItemNumber());
        assertEquals(5, lastPage.items().size());
        assertEquals("Barang-41", lastPage.items().getFirst());
        assertEquals("Barang-45", lastPage.items().getLast());
        assertEquals("Halaman 3 dari 3 (Menampilkan 41-45 dari 45 barang)",
                CliPaginator.formatPageInfo(lastPage, "barang"));
    }

    @Test
    void handlesEmptyAndNullListWithoutError() {
        Page<String> emptyPage = CliPaginator.getPage(List.of(), 1, 20);
        assertTrue(emptyPage.isEmpty());
        assertEquals(0, emptyPage.currentPage());
        assertEquals(0, emptyPage.totalPages());
        assertEquals(0, emptyPage.totalItems());
        assertEquals(0, emptyPage.startIndex());
        assertEquals(0, emptyPage.endIndex());
        assertEquals(0, emptyPage.startItemNumber());
        assertEquals(0, emptyPage.endItemNumber());
        assertFalse(emptyPage.hasNext());
        assertFalse(emptyPage.hasPrevious());

        Page<String> nullPage = CliPaginator.getPage(null, 1, 20);
        assertTrue(nullPage.isEmpty());
        assertEquals(0, nullPage.totalPages());

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        List<Integer> renderedPages = new ArrayList<>();

        boolean navigated = CliPaginator.paginate(
                List.of(),
                20,
                "barang",
                "Belum ada data barang.",
                new Scanner(""),
                out,
                page -> renderedPages.add(page.currentPage())
        );

        assertFalse(navigated);
        assertTrue(renderedPages.isEmpty());
        assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("Belum ada data barang."));
    }

    @Test
    void throwsOnOutOfRangePageNumber() {
        List<String> items = IntStream.rangeClosed(1, 45)
                .mapToObj(i -> "Barang-" + i)
                .toList();

        assertThrows(IllegalArgumentException.class, () -> CliPaginator.getPage(items, 0, 20));
        assertThrows(IllegalArgumentException.class, () -> CliPaginator.getPage(items, -1, 20));
        assertThrows(IllegalArgumentException.class, () -> CliPaginator.getPage(items, 4, 20));
    }

    @Test
    void singlePageDisplaysWithoutForcingNavigation() {
        List<String> items = IntStream.rangeClosed(1, 20)
                .mapToObj(i -> "Barang-" + i)
                .toList();

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        List<Integer> renderedPages = new ArrayList<>();

        boolean navigated = CliPaginator.paginate(
                items,
                20,
                "barang",
                "Belum ada data barang.",
                new Scanner(""),
                out,
                page -> renderedPages.add(page.currentPage())
        );

        String output = buffer.toString(StandardCharsets.UTF_8);
        assertFalse(navigated);
        assertEquals(List.of(1), renderedPages);
        assertTrue(output.contains("Halaman 1 dari 1 (Menampilkan 1-20 dari 20 barang)"));
        assertFalse(output.contains("Navigasi:"));
    }

    @Test
    void interactiveNavigationHandlesNextPrevJumpWarningsAndExit() {
        List<String> items = IntStream.rangeClosed(1, 45)
                .mapToObj(i -> "Barang-" + i)
                .toList();

        String simulatedInput = String.join(System.lineSeparator(),
                "P",    // halaman 1 -> peringatan halaman pertama
                "xyz",  // input tidak valid
                "9",    // nomor halaman di luar rentang
                "N",    // pindah ke halaman 2
                "3",    // lompat ke halaman 3
                "N",    // halaman 3 -> peringatan halaman terakhir
                "P",    // kembali ke halaman 2
                "Q"     // keluar
        ) + System.lineSeparator();

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        List<Integer> renderedPages = new ArrayList<>();

        boolean navigated = CliPaginator.paginate(
                items,
                20,
                "barang",
                "Belum ada data barang.",
                new Scanner(simulatedInput),
                out,
                page -> renderedPages.add(page.currentPage())
        );

        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(navigated);
        assertEquals(List.of(1, 2, 3, 2), renderedPages);
        assertTrue(output.contains("Halaman 1 dari 3 (Menampilkan 1-20 dari 45 barang)"));
        assertTrue(output.contains("Halaman 2 dari 3 (Menampilkan 21-40 dari 45 barang)"));
        assertTrue(output.contains("Halaman 3 dari 3 (Menampilkan 41-45 dari 45 barang)"));
        assertTrue(output.contains("Sudah berada di halaman pertama"));
        assertTrue(output.contains("Input tidak valid"));
        assertTrue(output.contains("Nomor halaman tidak valid"));
        assertTrue(output.contains("Sudah berada di halaman terakhir"));
    }

    @Test
    void interactiveNavigationExitsWithZero() {
        List<String> items = IntStream.rangeClosed(1, 25)
                .mapToObj(i -> "Barang-" + i)
                .toList();

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);

        boolean navigated = CliPaginator.paginate(
                items,
                20,
                "barang",
                "Belum ada data barang.",
                new Scanner("0" + System.lineSeparator()),
                out,
                page -> {}
        );

        assertTrue(navigated);
        assertTrue(buffer.toString(StandardCharsets.UTF_8)
                .contains("Halaman 1 dari 2 (Menampilkan 1-20 dari 25 barang)"));
    }
}
