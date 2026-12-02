package edu.campus.library.repository;

import edu.campus.library.domain.Loan;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class JpaLoanRepository implements LoanRepository {

    @PersistenceContext(unitName = "library")
    private EntityManager em;

    @Override
    public List<Loan> findAll() {

        return em.createQuery("SELECT l FROM Loan l " + "JOIN FETCH l.book " + "JOIN FETCH l.member " + "ORDER BY l.id", Loan.class).getResultList();
    }

    @Override
    public Optional<Loan> find(long id) {

        List<Loan> result = em.createQuery(
                        "SELECT l FROM Loan l " + "JOIN FETCH l.book " +
                                "JOIN FETCH l.member " + "WHERE l.id = :id", Loan.class
        ).setParameter("id", id).getResultList();

        return result.stream().findFirst();
    }

    @Override
    @Transactional
    public Loan save(Loan loan) {

        if (loan.getId() == null) {

            em.persist(loan);

            return loan;
        }

        return em.merge(loan);
    }

    @Override
    public List<Loan> findActiveByBookId(long bookId) {

        return em.createQuery(
                        "SELECT l FROM Loan l " + "WHERE l.book.id = :bookId " +
                                "AND l.returnedAt IS NULL", Loan.class
                ).setParameter("bookId", bookId).getResultList();
    }

    @Override
    public long countActiveByMemberId(long memberId) {

        return em.createQuery(
                        "SELECT COUNT(l) FROM Loan l " + "WHERE l.member.id = :memberId " +
                                "AND l.returnedAt IS NULL", Long.class
                ).setParameter("memberId", memberId).getSingleResult();
    }
}