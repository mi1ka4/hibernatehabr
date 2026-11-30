package ru.habr.hibernate.example.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import ru.habr.hibernate.example.dto.ParsedPublicationDto;
import ru.habr.hibernate.example.entity.Author;
import ru.habr.hibernate.example.entity.Category;
import ru.habr.hibernate.example.entity.Info;
import ru.habr.hibernate.example.entity.Publication;
import ru.habr.hibernate.example.entity.Comment;

/** Создаёт сущности из результатов парсинга и обновляет данные существующих сущностей. */
public class PublicationMapper {

    public Comment toCommentEntity(ParsedPublicationDto.ParsedCommentDto dto) {
        Comment comment = new Comment();
        comment.setAuthorName(dto.author());
        comment.setPublishedAt(dto.publishedAt());
        comment.setText(dto.text());
        return comment;
    }

    public List<Comment> toCommentEntities(List<ParsedPublicationDto.ParsedCommentDto> dtos) {
        List<Comment> comments = new ArrayList<>();
        for (ParsedPublicationDto.ParsedCommentDto comDto : dtos){
            Comment com = toCommentEntity(comDto);
            comments.add(com);
        }
        return comments;
    }

    public Author toAuthorEntity(ParsedPublicationDto.ParsedAuthorDto dto) {
        Author author = new Author();
        author.setNickname(dto.nickname());
        author.setName(dto.name());
        author.setRating(dto.rating());
        author.setFollowersCount(dto.followersCount());
        return author;
    }

    public Category toCategoryEntity(ParsedPublicationDto.ParsedCategoryDto dto) {
        Category category = new Category();
        category.setSlug(dto.slug());
        category.setTitle(dto.title());
        return category;
    }

    /**
     * Собирает новую сущность публикации для последующего сохранения.
     *
     * @param dto данные публикации
     * @param author подготовленная сущность автора
     * @param categories подготовленные категории
     * @param comments подготовленные комментарии, допускается {@code null}
     * @return новая сущность публикации
     */
    public Publication toPublicationEntity(ParsedPublicationDto dto, Author author, Set<Category> categories, List<Comment> comments) {
        Publication publication = new Publication();
        Info info = new Info();
        info.setFullTextUrl(dto.fullTextUrl());
        info.setImageUrl(dto.imageUrl());
        publication.setInfo(info);
        publication.setTitle(dto.title());
        publication.setPublishedAt(dto.publishedAt());
        publication.setReadingTime(dto.readingTime());
        publication.setViewsCount(dto.viewsCount());
        publication.setPreviewText(dto.previewText());
        author.addPublication(publication);
        categories.forEach(publication::addCategory);
        if (comments != null) {
            for (Comment comment : comments) {
                publication.addComment(comment);
            }
        }
        

        return publication;
    }


    public void updateAuthorEntity(Author author, ParsedPublicationDto.ParsedAuthorDto dto) {
        author.setName(dto.name());
        author.setRating(dto.rating());
        author.setFollowersCount(dto.followersCount());
    }


    public void updateCategoryEntity(Category category, ParsedPublicationDto.ParsedCategoryDto dto) {
        category.setTitle(dto.title());
    }


    /**
     * Обновляет существующую публикацию данными очередного парсинга.
     *
     * @param publication сущность, которую нужно обновить
     * @param dto актуальные данные публикации
     * @param author актуальный автор публикации
     * @param categories актуальный набор категорий
     * @param comments актуальный список комментариев, при {@code null} список очищается
     */
    public void updatePublicationEntity(Publication publication, ParsedPublicationDto dto, Author author, Set<Category> categories, List<Comment> comments) {
        publication.setTitle(dto.title());
        publication.setPublishedAt(dto.publishedAt());
        publication.setReadingTime(dto.readingTime());
        publication.setViewsCount(dto.viewsCount());
        publication.setPreviewText(dto.previewText());
        
        publication.setAuthor(author);
        
        publication.getCategories().clear();
        publication.getCategories().addAll(categories);

        Info info = publication.getInfo();
        if (info == null) {
            info = new Info();
            publication.setInfo(info);
        }
        info.setFullTextUrl(dto.fullTextUrl());
        info.setImageUrl(dto.imageUrl());
        
        publication.getComments().clear();
        if (comments != null) {
            for (Comment comment : comments) {
                publication.addComment(comment);
            }
        }

    }
}
