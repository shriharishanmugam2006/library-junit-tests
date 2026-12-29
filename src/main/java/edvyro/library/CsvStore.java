package edvyro.library;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reads and writes library CSV files. */
public final class CsvStore {
    public static final String HEADER = "book_id,title,author,category,year,status,borrower_id,due_date";

    private CsvStore() {
    }

    public static LoadResult load(Path file) {
        List<String> warnings = new ArrayList<>();
        if (!Files.exists(file)) {
            warnings.add("File not found: " + file);
            return new LoadResult(new ArrayList<>(), warnings);
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            warnings.add("Could not read " + file + ": " + e.getMessage());
            return new LoadResult(new ArrayList<>(), warnings);
        }
        if (lines.isEmpty()) {
            return new LoadResult(new ArrayList<>(), warnings);
        }
        if (!lines.get(0).trim().equals(HEADER)) {
            warnings.add("Line 1: unexpected header");
        }
        Map<String, Book> byId = new LinkedHashMap<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            try {
                Book b = parseRow(line.split(",", -1));
                if (byId.putIfAbsent(b.getId(), b) != null) {
                    warnings.add("Line " + (i + 1) + ": duplicate book ID " + b.getId());
                }
            } catch (IllegalArgumentException | DateTimeParseException e) {
                warnings.add("Line " + (i + 1) + ": " + e.getMessage());
            }
        }
        return new LoadResult(new ArrayList<>(byId.values()), warnings);
    }

    static Book parseRow(String[] c) {
        if (c.length != 8) {
            throw new IllegalArgumentException("expected 8 columns, found " + c.length);
        }
        int year;
        try {
            year = Integer.parseInt(c[4].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("bad year \"" + c[4] + "\"");
        }
        Status status = Status.fromFile(c[5]);
        String borrower = c[6].trim();
        String due = c[7].trim();
        if (status == Status.BORROWED) {
            if (borrower.isEmpty() || due.isEmpty()) {
                throw new IllegalArgumentException("borrowed book needs a borrower and a due date");
            }
            return new Book(c[0].trim(), c[1].trim(), c[2].trim(), c[3].trim(), year, status, borrower, LocalDate.parse(due));
        }
        return new Book(c[0].trim(), c[1].trim(), c[2].trim(), c[3].trim(), year, status, null, null);
    }

    public static void save(Path file, Collection<Book> books) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Book b : books) {
            lines.add(String.join(",", b.getId(), b.getTitle(), b.getAuthor(), b.getCategory(), String.valueOf(b.getYear()),
                    b.getStatus().toFile(), b.getBorrowerId() == null ? "" : b.getBorrowerId(),
                    b.getDueDate() == null ? "" : b.getDueDate().toString()));
        }
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(tmp, lines, StandardCharsets.UTF_8);
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    }
}
