package ru.habr.hibernate.example.repository;

import java.util.List;
import java.util.Optional;

import org.hibernate.SessionFactory;

import ru.habr.hibernate.example.entity.Publication;

public class PublicationRepository extends BaseRepository<Publication, Long> {
    public PublicationRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Publication.class);
    }
    /**
     * Ищет публикацию по URL полного текста.
     *
     * @param url URL полного текста публикации
     * @return найденная публикация или пустой {@link Optional}
     */
    public Optional<Publication> findByFullTextUrl(String url) {
        return getSession().createQuery(
            "SELECT p FROM Publication p JOIN FETCH p.info WHERE p.info.fullTextUrl = :url",
            Publication.class)
            .setParameter("url", url)
            .uniqueResultOptional();
    }
    public List<Publication> findAllWithDetails() {
        return getSession().createQuery(
            "SELECT DISTINCT p FROM Publication p " +
            "LEFT JOIN FETCH p.author " +
            "LEFT JOIN FETCH p.info " +
            "LEFT JOIN FETCH p.categories",
            Publication.class)
            .getResultList();
    }
}
