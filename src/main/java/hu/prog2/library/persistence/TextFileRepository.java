package hu.prog2.library.persistence;

import hu.prog2.library.domain.ItemFactory;
import hu.prog2.library.domain.ItemType;
import hu.prog2.library.domain.LibraryItem;
import hu.prog2.library.domain.Loan;
import hu.prog2.library.domain.Member;
import hu.prog2.library.exception.LibraryException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves the data into three ';' separated text files:
 * <pre>
 * items.txt   : TYPE;id;title;year;detail
 * members.txt : id;name;email
 * loans.txt   : itemId;memberId;loanDate;dueDate;returnDate (or -)
 * </pre>
 */
public class TextFileRepository implements LibraryRepository {
    private static final String SEPARATOR = ";";
    private static final String NO_DATE = "-";

    private final Path itemsFile;
    private final Path membersFile;
    private final Path loansFile;
    private final ItemFactory factory;

    public TextFileRepository(Path directory, ItemFactory factory) {
        this.itemsFile = directory.resolve("items.txt");
        this.membersFile = directory.resolve("members.txt");
        this.loansFile = directory.resolve("loans.txt");
        this.factory = factory;
    }

    @Override
    public boolean isEmpty() {
        return !Files.exists(itemsFile) && !Files.exists(membersFile) && !Files.exists(loansFile);
    }

    // ---------------------------------------------------------------- saving

    @Override
    public void save(LibraryData data) throws LibraryException {
        List<String> itemLines = new ArrayList<>();
        for (LibraryItem item : data.items()) {
            itemLines.add(join(item.getType().name(), item.getId(), item.getTitle(), item.getYear(), item.getDetail()));
        }
        List<String> memberLines = new ArrayList<>();
        for (Member member : data.members()) {
            memberLines.add(join(member.getId(), member.getName(), member.getEmail()));
        }
        List<String> loanLines = new ArrayList<>();
        for (Loan loan : data.loans()) {
            String returned = loan.getReturnDate() == null ? NO_DATE : loan.getReturnDate().toString();
            loanLines.add(join(loan.getItem().getId(), loan.getMember().getId(),
                    loan.getLoanDate(), loan.getDueDate(), returned));
        }
        writeLines(itemsFile, itemLines);
        writeLines(membersFile, memberLines);
        writeLines(loansFile, loanLines);
    }

    private void writeLines(Path file, List<String> lines) throws LibraryException {
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
        } catch (IOException e) {
            throw new LibraryException("Cannot create data directory: " + file.getParent(), e);
        }
        // try-with-resources: the writer is closed automatically, even if an exception happens
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new LibraryException("Cannot write file: " + file, e);
        }
    }

    private String join(Object... values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) sb.append(SEPARATOR);
            sb.append(values[i]);
        }
        return sb.toString();
    }

    // --------------------------------------------------------------- loading

    @Override
    public LibraryData load() throws LibraryException {
        try {
            return loadAll();
        } catch (IllegalArgumentException | DateTimeParseException e) {
            // bad number, unknown type, invalid e-mail, bad date... in a saved file
            throw new LibraryException("Saved data is corrupt: " + e.getMessage(), e);
        }
    }

    private LibraryData loadAll() throws LibraryException {
        // Maps by ID, so loans can find their item and member
        Map<Integer, LibraryItem> items = new HashMap<>();
        for (String[] parts : readLines(itemsFile, 5)) {
            LibraryItem item = factory.restore(ItemType.valueOf(parts[0]), Integer.parseInt(parts[1]),
                    parts[2], Integer.parseInt(parts[3]), parts[4]);
            items.put(item.getId(), item);
        }

        Map<Integer, Member> members = new HashMap<>();
        for (String[] parts : readLines(membersFile, 3)) {
            Member member = new Member(Integer.parseInt(parts[0]), parts[1], parts[2]);
            members.put(member.getId(), member);
        }

        List<Loan> loans = new ArrayList<>();
        for (String[] parts : readLines(loansFile, 5)) {
            LibraryItem item = items.get(Integer.parseInt(parts[0]));
            Member member = members.get(Integer.parseInt(parts[1]));
            if (item == null || member == null) {
                throw new LibraryException("Corrupt " + loansFile + ": unknown item or member in line " + String.join(SEPARATOR, parts));
            }
            LocalDate returned = parts[4].equals(NO_DATE) ? null : LocalDate.parse(parts[4]);
            loans.add(new Loan(item, member, LocalDate.parse(parts[2]), LocalDate.parse(parts[3]), returned));
        }

        return new LibraryData(new ArrayList<>(items.values()), new ArrayList<>(members.values()), loans);
    }

    /**
     * Reads a file line by line and splits each line. A missing file means "no data yet".
     * Every parsing problem is turned into a LibraryException that tells the file and line number.
     */
    private List<String[]> readLines(Path file, int expectedParts) throws LibraryException {
        List<String[]> result = new ArrayList<>();
        if (!Files.exists(file)) return result;

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;
                String[] parts = line.split(SEPARATOR, -1);
                if (parts.length != expectedParts) {
                    throw new LibraryException(file + " line " + lineNumber + ": expected "
                            + expectedParts + " fields but found " + parts.length);
                }
                result.add(parts);
            }
        } catch (IOException e) {
            throw new LibraryException("Cannot read file: " + file, e);
        }
        return result;
    }
}
