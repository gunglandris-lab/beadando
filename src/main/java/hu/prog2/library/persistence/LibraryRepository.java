package hu.prog2.library.persistence;

import hu.prog2.library.exception.LibraryException;

/**
 * Contract for storing the library data. The service only knows this interface,
 * so the storage (text files, JSON, database...) could be replaced without changing the service.
 */
public interface LibraryRepository {
    LibraryData load() throws LibraryException;

    void save(LibraryData data) throws LibraryException;

    /** True if there is no saved data yet (first start). */
    boolean isEmpty();
}
