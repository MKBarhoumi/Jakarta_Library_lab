package edu.campus.library.repository;

import edu.campus.library.domain.Member;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class JpaMemberRepository implements MemberRepository {

    @PersistenceContext(unitName = "library")
    private EntityManager em;

    @Override
    public List<Member> findAll() {
        return em.createQuery(
                "SELECT m FROM Member m ORDER BY m.id",
                Member.class).getResultList();
    }

    @Override
    public Optional<Member> find(long id) {
        return Optional.ofNullable(em.find(Member.class, id));
    }

    @Override
    @Transactional
    public Member save(Member member) {
        if (member.getId() == null) {
            em.persist(member);
            return member;
        }

        return em.merge(member);
    }
}
