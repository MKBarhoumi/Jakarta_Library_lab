package edu.campus.library.service;

import edu.campus.library.domain.Book;
import edu.campus.library.domain.NewBook;
import edu.campus.library.repository.BookRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import java.util.List;

@ApplicationScoped
@Logged
@Transactional
public class BookService {

    private BookRepository repository;

    protected BookService() {
    }

    @Inject
    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> findAll() {
        return repository.findAll();
    }

    public Book find(long id) {
        return repository.find(id)
                .orElseThrow(NotFoundException::new);
    }

    public Book create(NewBook request) {
        Book book = new Book(request.title(), request.author(), request.isbn());

        return repository.save(book);
    }

    public Book update(long id, NewBook request) {
        Book book = find(id);

        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setIsbn(request.isbn());

        return repository.save(book);
    }

    public void delete(long id) {
        find(id);
        repository.delete(id);
    }
}