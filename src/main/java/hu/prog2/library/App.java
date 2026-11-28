package hu.prog2.library;

import hu.prog2.library.domain.ItemFactory;
import hu.prog2.library.exception.LibraryException;
import hu.prog2.library.persistence.LibraryRepository;
import hu.prog2.library.persistence.TextFileRepository;
import hu.prog2.library.service.LibraryService;
import hu.prog2.library.ui.ConsoleMenu;

import java.nio.file.Path;
import java.util.Scanner;

/** Entry point: builds the objects, loads the data and starts the menu. */
public class App {
    public static void main(String[] args) {
        // the data folder can be given as the first argument, default: ./data
        Path dataDir = Path.of(args.length > 0 ? args[0] : "data");

        ItemFactory factory = new ItemFactory();
        LibraryRepository repository = new TextFileRepository(dataDir, factory);
        LibraryService service = new LibraryService(factory, repository);

        try {
            service.load();
        } catch (LibraryException e) {
            System.out.println("Could not load saved data: " + e.getMessage());
            System.out.println("Fix or delete the files in '" + dataDir + "' and start again.");
            return; // do not continue, otherwise the next save would overwrite the old data
        }

        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleMenu(service, scanner).run();
        }
    }
}
