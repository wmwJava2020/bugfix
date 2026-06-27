package com.bookshop.repository;

import com.bookshop.model.Book;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Simple in-memory store of the books on the shelf. No database is
 * required to run this application.
 */
@Repository
public class BookRepository {

    private final Map<Long, Book> books = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public BookRepository() {
        save(new Book(null, "The Pragmatic Programmer", "David Thomas & Andrew Hunt", new BigDecimal("32.50")));
        save(new Book(null, "Clean Code", "Robert C. Martin", new BigDecimal("28.75")));
        save(new Book(null, "Effective Java", "Joshua Bloch", new BigDecimal("34.50")));
        save(new Book(null, "Design Patterns", "Erich Gamma, Richard Helm, Ralph Johnson & John Vlissides", new BigDecimal("39.75")));
        save(new Book(null, "Refactoring", "Martin Fowler", new BigDecimal("36.25")));
    }

    public Book save(Book book) {
        if (book.getId() == null) {
            book.setId(idGenerator.getAndIncrement());
        }
        books.put(book.getId(), book);
        return book;
    }

    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(books.get(id));
    }
}
