package ru.habr.hibernate.example.mapper;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import ru.habr.hibernate.example.TestData;

public class ArticleMapperTest {
    private final PublicationMapper mapper = new PublicationMapper();

    private final String URL = "https://habr.com/ru/articles/100/";

    @Test
    void createsPublicationWithBidirectionalLinks() {
        var data = TestData.dto(URL, "Статья", 100, "4.20", "alice", "java");
        var author = mapper.toAuthorEntity(data.author());
        var category = mapper.toCategoryEntity(data.categories().getFirst());
        var comments = mapper.toCommentEntities(data.comments());

        var publication = mapper.toPublicationEntity(
                data, author, new HashSet<>(Set.of(category)), comments);

        assertAll(
                () -> assertEquals(data.title(), publication.getTitle()),
                () -> assertEquals(data.fullTextUrl(), publication.getInfo().getFullTextUrl()),
                () -> assertSame(publication, publication.getInfo().getPublication()),
                () -> assertSame(comments.getFirst(), publication.getComments().getFirst()),
                () -> assertSame(publication, comments.getFirst().getPublication()),
                () -> assertSame(author, publication.getAuthor()),
                () -> assertTrue(publication.getCategories().contains(category)),
                () -> assertTrue(author.getPublications().stream()
                        .anyMatch(p -> p == publication), "Обратная ссылка у автора"),
                () -> assertTrue(category.getPublications().stream()
                        .anyMatch(p -> p == publication), "Обратная ссылка у рубрики")
        );
    }

    @Test
    void updatesPublicationWithoutChangingId() {
        var oldData = TestData.dto(URL, "Старый заголовок", 100, "4.20", "alice", "java");
        var newData = TestData.dto(URL, "Новый заголовок", 250, "4.80", "alice", "java");
        var author = mapper.toAuthorEntity(oldData.author());
        var category = mapper.toCategoryEntity(oldData.categories().getFirst());
        var publication = mapper.toPublicationEntity(
                oldData, author, new HashSet<>(Set.of(category)),
                mapper.toCommentEntities(oldData.comments()));
        publication.setId(42L);

        mapper.updatePublicationEntity(
                publication, newData, author, Set.of(category),
                mapper.toCommentEntities(newData.comments()));

        assertEquals(42L, publication.getId());
        assertEquals("Новый заголовок", publication.getTitle());
        assertEquals(250, publication.getViewsCount());
        assertEquals(URL, publication.getInfo().getFullTextUrl());
    }
    
}