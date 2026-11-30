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

        when(authorRepository.save(any(Author.class))).thenAnswer(call -> call.getArgument(0));
        when(categoryRepository.save(any(Category.class))).thenAnswer(call -> call.getArgument(0));
    }



}
