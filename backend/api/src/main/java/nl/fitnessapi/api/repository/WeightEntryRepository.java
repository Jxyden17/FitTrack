package nl.fitnessapi.api.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import nl.fitnessapi.api.model.WeightEntry;
import nl.fitnessapi.api.repository.interfaces.IWeightEntryRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class WeightEntryRepository implements IWeightEntryRepository {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<WeightEntry> findAllByUserIdOrderByMeasuredAtDesc(Long userId) {
        return entityManager.createQuery(
                        "select e from WeightEntry e where e.userId = :userId order by e.measuredAt desc, e.id desc",
                        WeightEntry.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public Optional<WeightEntry> findByIdAndUserId(Long id, Long userId) {
        try {
            return Optional.of(entityManager.createQuery(
                            "select e from WeightEntry e where e.id = :id and e.userId = :userId",
                            WeightEntry.class)
                    .setParameter("id", id)
                    .setParameter("userId", userId)
                    .getSingleResult());
        } catch (NoResultException exception) {
            return Optional.empty();
        }
    }

    @Override
    public WeightEntry save(WeightEntry entry) {
        if (entry.getId() == null) {
            entityManager.persist(entry);
            return entry;
        }

        return entityManager.merge(entry);
    }

    @Override
    public void delete(WeightEntry entry) {
        entityManager.remove(entityManager.contains(entry) ? entry : entityManager.merge(entry));
    }
}


