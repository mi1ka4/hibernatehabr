package ru.habr.hibernate.example.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.habr.hibernate.example.TestData;
import ru.habr.hibernate.example.entity.Author;
import ru.habr.hibernate.example.entity.Category;
import ru.habr.hibernate.example.entity.Comment;
import ru.habr.hibernate.example.entity.Info;
import ru.habr.hibernate.example.entity.Publication;
import ru.habr.hibernate.example.mapper.PublicationMapper;
import ru.habr.hibernate.example.repository.AuthorRepository;
import ru.habr.hibernate.example.repository.CategoryRepository;
import ru.habr.hibernate.example.repository.PublicationRepository;
import ru.habr.hibernate.example.service.HabrSyncService;

public class HabrSyncIntegrationTest {
    private SessionFactory factory;
    private PublicationRepository publications;
    private PublicationMapper mapper;
    private HabrSyncService service;

    private final String URL = "https://habr.com/ru/articles/1/";


    @BeforeEach
    void setUp() {
        factory = new Configuration().configure().setProperty("hibernate.connection.url", "jdbc:h2:mem:habr_" + UUID.randomUUID()).buildSessionFactory();
        publications = new PublicationRepository(factory);
        mapper = new PublicationMapper();
        service = new HabrSyncService(factory, new AuthorRepository(factory),
                new CategoryRepository(factory), publications, mapper);
    }

    @AfterEach
    void tearDown() {
        if (factory != null) factory.close();
        
    }

    private static long count(Session session, Class<?> entity) {
        return session.createQuery("select count(e) from " + entity.getSimpleName() + " e", Long.class)
                .getSingleResult();
    }

    private static Publication findByUrl(Session session, String url) {
        return session.createQuery("from Publication p where p.info.fullTextUrl = :url", Publication.class)
                .setParameter("url", url)
                .getSingleResult();
    }

    @Test
    void savesSharedAuthorAndCategory() {
        String secondUrl = "https://habr.com/ru/articles/101/";
        service.saveOrUpdateArticles(List.of(
                TestData.dto(URL, "Первая", 100, "4.20", "alice", "java"),
                TestData.dto(secondUrl, "Вторая", 200, "4.20", "alice", "java")));

        factory.inTransaction(session -> {
            assertEquals(2L, count(session, Publication.class));
            assertEquals(1L, count(session, Author.class));
            assertEquals(1L, count(session, Category.class));

            var first = findByUrl(session, URL);
            var second = findByUrl(session, secondUrl);
            assertEquals(first.getAuthor().getId(), second.getAuthor().getId());
            assertEquals(1, first.getCategories().size());
            assertEquals(1, second.getCategories().size());
            assertEquals(first.getCategories().iterator().next().getId(), second.getCategories().iterator().next().getId());
        });
    }

    @Test
    void resyncsWithoutDuplicates() {
        service.saveOrUpdateArticles(List.of(TestData.dto(URL, "Статья", 100, "4.20", "alice", "java")));
        Long originalId = factory.fromTransaction(session -> findByUrl(session, URL).getId());

        service.saveOrUpdateArticles(List.of(TestData.dto(URL, "Статья", 250, "4.80", "alice", "java")));

        factory.inTransaction(session -> {
            var publication = findByUrl(session, URL);
            assertEquals(originalId, publication.getId());
            assertEquals(250, publication.getViewsCount());
            assertEquals(0, new BigDecimal("4.80").compareTo(publication.getAuthor().getRating()));
            assertEquals(1L, count(session, Publication.class));
            assertEquals(1L, count(session, Author.class));
            assertEquals(1L, count(session, Category.class));
            assertEquals(1L, count(session, Comment.class));
        });
    }

    @Test
    void rollsBackInvalidArticle() {
        service.saveOrUpdateArticles(List.of(TestData.dto(URL, null, 100, "4.20", "alice", "java")));

        factory.inTransaction(session -> {
            for (var entity : List.of(Publication.class, Author.class, Category.class,
                    Info.class, Comment.class)) {
                assertEquals(0L, count(session, entity), entity.getSimpleName());
            }
            assertEquals(0L, session.createNativeQuery("select count(*) from publication_categories", Long.class).getSingleResult());
        });
    }

    @Test
    void staysInHashSetAfterSave() {
        var data = TestData.dto(URL, "Статья", 100, "4.20", "alice", "java");
        var session = factory.getCurrentSession();
        var transaction = session.beginTransaction();

        try {
            var author = new AuthorRepository(factory).save(mapper.toAuthorEntity(data.author()));
            var publication = mapper.toPublicationEntity(
                    data, author, new HashSet<>(), List.of());
            var set = new HashSet<Publication>();

            assertNull(publication.getId());
            set.add(publication);
            int originalHash = publication.hashCode();

            publications.save(publication);
            session.flush();

            assertNotNull(publication.getId());
            assertEquals(originalHash, publication.hashCode());
            assertTrue(set.contains(publication));
            transaction.commit();
        } finally {
            if (transaction.isActive()) {
                transaction.rollback();
            }
        }
    }
}
