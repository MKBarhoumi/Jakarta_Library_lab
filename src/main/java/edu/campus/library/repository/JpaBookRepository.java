package edu.campus.library.repository;

import edu.campus.library.domain.Book;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class JpaBookRepository implements BookRepository {

    @PersistenceContext(unitName = "library")
    private EntityManager em;

    @Override
    public List<Book> findAll() {
        return em.createQuery(
                "SELECT b FROM Book b ORDER BY b.id",
                Book.class).getResultList();
    }

    @Override
    public Optional<Book> find(long id) {
        return Optional.ofNullable(em.find(Book.class, id));
    }

    @Override
    @Transactional
    public Book save(Book book) {
        Book saved;

        if (book.getId() == null) {
            em.persist(book);
            saved = book;
        } else {
            saved = em.merge(book);
        }

        em.flush();

        return saved;
    }

    @Override
    @Transactional
    public boolean delete(long id) {
        Book book = em.find(Book.class, id);

        if (book == null) {
            return false;
        }

        em.remove(book);
        return true;
    }
}
