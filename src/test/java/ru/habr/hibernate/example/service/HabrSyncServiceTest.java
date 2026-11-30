package ru.habr.hibernate.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.habr.hibernate.example.TestData;
import ru.habr.hibernate.example.entity.Author;
import ru.habr.hibernate.example.entity.Category;
import ru.habr.hibernate.example.entity.Publication;
import ru.habr.hibernate.example.mapper.PublicationMapper;
import ru.habr.hibernate.example.repository.AuthorRepository;
import ru.habr.hibernate.example.repository.CategoryRepository;
import ru.habr.hibernate.example.repository.PublicationRepository;

@ExtendWith(MockitoExtension.class)
public class HabrSyncServiceTest {
    @Mock private SessionFactory sessionFactory;
    @Mock private Session session;
    @Mock private Transaction transaction;
    @Mock private AuthorRepository authorRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private PublicationRepository publicationRepository;
    @Spy private PublicationMapper mapper = new PublicationMapper();

    private HabrSyncService service;
    private final String URL = "https://habr.com/ru/articles/100/";

    @BeforeEach
    void setUp() {
        when(sessionFactory.getCurrentSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        service = new HabrSyncService(
                sessionFactory, authorRepository, categoryRepository, publicationRepository, mapper);
    }

    private void prepareNewArticle() {
        when(authorRepository.findByNickname("alice")).thenReturn(Optional.empty());
        when(categoryRepository.findBySlug("java")).thenReturn(Optional.empty());
        when(publicationRepository.findByFullTextUrl(URL)).thenReturn(Optional.empty());

        // Реальные save возвращают переданную сущность. Воспроизводим это поведение.
        when(authorRepository.save(any(Author.class))).thenAnswer(call -> call.getArgument(0));
        when(categoryRepository.save(any(Category.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void savesNewArticleAndCommits() {
        prepareNewArticle();

        service.saveOrUpdateArticles(List.of(TestData.dto(URL, "Статья", 100, "4.20", "alice", "java")));

        var saved = ArgumentCaptor.forClass(Publication.class);
        verify(authorRepository).save(any(Author.class));
        verify(categoryRepository).save(any(Category.class));
        verify(publicationRepository).save(saved.capture());
        assertEquals(URL, saved.getValue().getInfo().getFullTextUrl());
        assertEquals("alice", saved.getValue().getAuthor().getNickname());
        verify(transaction).commit();
        verify(transaction, never()).rollback();
    }

    @Test
    void updatesExistingArticleWithoutInsertingDuplicates() {
        var oldData = TestData.dto(URL, "Статья", 100, "4.20", "alice", "java");
        var newData = TestData.dto(URL, "Статья", 250, "4.80", "alice", "java");
        var author = mapper.toAuthorEntity(oldData.author());
        var category = mapper.toCategoryEntity(oldData.categories().getFirst());
        var publication = mapper.toPublicationEntity(
                oldData, author, new HashSet<>(Set.of(category)),
                mapper.toCommentEntities(oldData.comments()));
        publication.setId(42L);

        when(authorRepository.findByNickname("alice")).thenReturn(Optional.of(author));
        when(categoryRepository.findBySlug("java")).thenReturn(Optional.of(category));
        when(publicationRepository.findByFullTextUrl(URL)).thenReturn(Optional.of(publication));

        service.saveOrUpdateArticles(List.of(newData));

        assertEquals(42L, publication.getId());
        assertEquals(250, publication.getViewsCount());
        assertEquals(new BigDecimal("4.80"), author.getRating());
        verify(publicationRepository, never()).save(any(Publication.class));
        verify(authorRepository, never()).save(any(Author.class));
        verify(categoryRepository, never()).save(any(Category.class));
        verify(transaction).commit();
    }

    @Test
    void rollsBackWhenSavingPublicationFails() {
        prepareNewArticle();
        when(transaction.isActive()).thenReturn(true);
        when(publicationRepository.save(any(Publication.class)))
                .thenThrow(new IllegalStateException("Ошибка сохранения"));

        service.saveOrUpdateArticles(List.of(TestData.dto(URL, "Статья", 100, "4.20", "alice", "java")));

        var order = inOrder(authorRepository, categoryRepository, publicationRepository, transaction);
        order.verify(authorRepository).save(any(Author.class));
        order.verify(categoryRepository).save(any(Category.class));
        order.verify(publicationRepository).save(any(Publication.class));
        order.verify(transaction).rollback();
        verify(transaction, never()).commit();
    }
}
