package edvyro.library;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LibraryTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 7);
    private Library library;

    private static LoadResult load(String name) {
        return CsvStore.load(Path.of("src/test/resources/" + name));
    }

    @BeforeEach
    void setUp() {
        library = new Library(load("library-records-sample.csv").books());
    }

    @Test
    void borrowAvailableBook() {
        Book book = library.borrow("B001", "M101", TODAY);
        assertFalse(book.isAvailable());
        assertEquals("M101", book.getBorrowerId());
    }

    @Test
    void dueDateIsFourteenDaysLater() {
        assertEquals(LocalDate.of(2026, 12, 21), library.borrow("B001", "M101", TODAY).getDueDate());
    }

    @Test
    void borrowedBookCannotBeBorrowedAgain() {
        assertThrows(LibraryException.class, () -> library.borrow("B002", "M101", TODAY));
    }

    @Test
    void unknownBookIsRefused() {
        assertThrows(LibraryException.class, () -> library.borrow("B999", "M101", TODAY));
    }

    @Test
    void badMemberIdsAreRefused() {
        for (String id : new String[] {"", "101", "m014", "M01"}) {
            assertThrows(LibraryException.class, () -> library.borrow("B001", id, TODAY));
        }
    }

    @Test
    void returnClearsBorrowerAndDueDate() {
        Book book = library.giveBack("B002");
        assertTrue(book.isAvailable());
        assertNull(book.getBorrowerId());
        assertNull(book.getDueDate());
    }

    @Test
    void returningAvailableBookIsRefused() {
        assertThrows(LibraryException.class, () -> library.giveBack("B005"));
    }

    @Test
    void searchIgnoresCase() {
        assertEquals(1, library.search("clean").size());
        assertEquals(1, library.search("CLEAN").size());
    }

    @Test
    void searchFindsAuthors() {
        assertEquals("B006", library.search("tanenbaum").get(0).getId());
    }

    @Test
    void emptyFileLoadsNothing() {
        assertTrue(load("empty.csv").books().isEmpty());
    }

    @Test
    void headerOnlyFileHasNoWarnings() {
        LoadResult result = load("header-only.csv");
        assertTrue(result.books().isEmpty());
        assertTrue(result.warnings().isEmpty());
    }

    @Test
    void badDateRowIsSkipped() {
        LoadResult result = load("bad-date.csv");
        assertEquals(2, result.books().size());
        assertTrue(result.warnings().get(0).startsWith("Line 3:"));
    }

    @Test
    void duplicateIdKeepsFirstBook() {
        LoadResult result = load("duplicate-id.csv");
        assertEquals("First Copy", result.books().get(0).getTitle());
        assertEquals(1, result.warnings().size());
    }

    @Test
    void wrongColumnRowIsSkipped() {
        LoadResult result = load("wrong-columns.csv");
        assertEquals(1, result.books().size());
        assertEquals(1, result.warnings().size());
    }

    @Test
    void missingFileGivesOneWarning() {
        LoadResult result = load("no-such-file.csv");
        assertTrue(result.books().isEmpty());
        assertEquals(1, result.warnings().size());
    }

    @Test
    void saveThenLoadGivesSameBooks() throws Exception {
        Path file = Files.createTempFile("books", ".csv");
        CsvStore.save(file, library.all());
        assertEquals(library.all(), CsvStore.load(file).books());
        Files.delete(file);
    }

    @Test
    void overdueListsEarliestFirst() {
        assertEquals("B004", library.overdue(TODAY).get(0).getId());
        assertEquals("B002", library.overdue(TODAY).get(1).getId());
    }
}
