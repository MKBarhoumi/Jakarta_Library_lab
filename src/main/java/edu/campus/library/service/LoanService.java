package edu.campus.library.service;

import edu.campus.library.domain.Book;
import edu.campus.library.domain.Loan;
import edu.campus.library.domain.Member;
import edu.campus.library.repository.BookRepository;
import edu.campus.library.repository.MemberRepository;
import edu.campus.library.repository.LoanRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.OptimisticLockException;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import java.io.IOException;
import java.time.Clock;
import java.util.List;

@ApplicationScoped
@Logged
@Transactional
public class LoanService {

    private BookRepository books;
    private MemberRepository members;
    private LoanRepository loans;
    private Clock clock;

    protected LoanService() {
    }

    @Inject
    private LoanEvents loanEvents;

    @Inject
    public LoanService(BookRepository books, MemberRepository members, LoanRepository loans, Clock clock) {
        this.books = books;
        this.members = members;
        this.loans = loans;
        this.clock = clock;
    }

    public List<Loan> findAll() {
        return loans.findAll();
    }

    public Loan find(long id) {
        return loans.find(id).orElseThrow(NotFoundException::new);
    }

    public Loan borrow(long bookId, long memberId) {

        Book book = books.find(bookId).orElseThrow(NotFoundException::new);

        if (!book.isAvailable()) {throw new ConflictException(
                    "This book is already borrowed.");
        }

        Member member = members.find(memberId).orElseThrow(NotFoundException::new);

        long activeLoans = loans.countActiveByMemberId(memberId);

        if (activeLoans >= 3) {throw new ConflictException(
                    "A member cannot have more than 3 active loans.");
        }

        book.setAvailable(false);

        try {
            books.save(book);} catch (OptimisticLockException exception) {
            throw new ConflictException("Another request borrowed this book first.");
        }

        Loan loan = new Loan(book, member, clock.instant());

        Loan savedLoan = loans.save(loan);
        loanEvents.loanCreated(savedLoan.getId());
        return savedLoan;


       // return loans.save(loan);
    }

    public Loan giveBack(long loanId) {

        Loan loan = loans.find(loanId).orElseThrow(NotFoundException::new);

        if (!loan.isActive()) {throw new ConflictException(
                    "This loan has already been returned.");
        }

        Book book = loan.getBook();

        loan.setReturnedAt(clock.instant());
        book.setAvailable(true);

        books.save(book);

        return loans.save(loan);
    }


    // Some test for lab 3 i will remove it later
    // runtime exception should roll back
    public void runtimeRollbackDemo(long bookId) {

        Book book = books.find(bookId).orElseThrow(NotFoundException::new);

        book.setAvailable(false);
        books.save(book);

        // Deliberately fail before creating a Loan
        throw new IllegalStateException("LAB Test: force runtime rollback");
    }

    // checked exception commits by default
    public void checkedCommitDemo(long bookId) throws IOException {

        Book book = books.find(bookId).orElseThrow(NotFoundException::new);

        book.setAvailable(false);
        books.save(book);

        throw new IOException("LAB Test: checked exception");
    }

    // checked exception explicitly rolls back
    @Transactional(rollbackOn = IOException.class)
    public void checkedRollbackDemo(long bookId) throws IOException {

        Book book = books.find(bookId).orElseThrow(NotFoundException::new);

        book.setAvailable(false);
        books.save(book);

        throw new IOException("LAB Test: checked exception with rollbackOn");
    }

}
