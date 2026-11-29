package ru.habr.hibernate.example.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import ru.habr.hibernate.example.dto.ParsedPublicationDto;
import ru.habr.hibernate.example.entity.Author;
import ru.habr.hibernate.example.entity.Category;
import ru.habr.hibernate.example.entity.Comment;
import ru.habr.hibernate.example.entity.Publication;
import ru.habr.hibernate.example.mapper.PublicationMapper;
import ru.habr.hibernate.example.repository.AuthorRepository;
import ru.habr.hibernate.example.repository.CategoryRepository;
import ru.habr.hibernate.example.repository.PublicationRepository;

/** Сохраняет результаты парсинга и обновляет уже известные публикации Хабра. */
public class HabrSyncService {
    private final SessionFactory sessionFactory;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final PublicationRepository publicationRepository;
    private final PublicationMapper publicationMapper;
    public HabrSyncService(SessionFactory sessionFactory,
                            AuthorRepository authorRepository,
                            CategoryRepository categoryRepository,
                            PublicationRepository publicationRepository,
                            PublicationMapper publicationMapper) {
        this.sessionFactory = sessionFactory;
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
        this.publicationRepository = publicationRepository;
        this.publicationMapper = publicationMapper;
    }

    private static final Logger log = LoggerFactory.getLogger(HabrSyncService.class);


    /**
     * Последовательно обрабатывает публикации, выделяя отдельную транзакцию для каждой.
     *
     * @param dtos публикации, полученные от парсера
     */
    public void saveOrUpdateArticles(List<ParsedPublicationDto> dtos){
        for (ParsedPublicationDto dto : dtos){
            saveOrUpdateSingleArticle(dto);
        }
    }


    /**
     * Ищет публикацию по URL полного текста и сохраняет новую или обновляет найденную.
     * При ошибке обработки откатывает активную транзакцию и записывает ошибку в журнал.
     *
     * @param dto данные одной публикации
     */
    private void saveOrUpdateSingleArticle(ParsedPublicationDto dto){
        Session session = sessionFactory.getCurrentSession();
        Transaction transaction = session.beginTransaction();

        try {
            Author author = getOrCreateAuthor(dto.author());
            Set<Category> categories = getOrCreateCategories(dto.categories());
            List<Comment> comments = publicationMapper.toCommentEntities(dto.comments());

            publicationRepository.findByFullTextUrl(dto.fullTextUrl()).ifPresentOrElse(
                existingPub -> publicationMapper.updatePublicationEntity(existingPub, dto, author, categories, comments),
                () -> {
                    Publication newPub = publicationMapper.toPublicationEntity(dto, author, categories, comments);
                    publicationRepository.save(newPub);
                }
            );

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            log.error("Ошибка при синхронизации статьи [{}]: {}", dto.fullTextUrl(), e.getMessage());
        }
    }

    private Author getOrCreateAuthor(ParsedPublicationDto.ParsedAuthorDto authorDto) {
        return authorRepository.findByNickname(authorDto.nickname())
                .map(existingAuthor -> {
                    publicationMapper.updateAuthorEntity(existingAuthor, authorDto);
                    return existingAuthor;
                })
                .orElseGet(() -> {
                    Author newAuthor = publicationMapper.toAuthorEntity(authorDto);
                    return authorRepository.save(newAuthor);
                });
    }

    private Set<Category> getOrCreateCategories(List<ParsedPublicationDto.ParsedCategoryDto> categoryDtos) {
        Set<Category> categories = new HashSet<>();
        for (ParsedPublicationDto.ParsedCategoryDto catDto : categoryDtos) {
            Category category = categoryRepository.findBySlug(catDto.slug())
                    .map(existingCategory -> {
                        publicationMapper.updateCategoryEntity(existingCategory, catDto);
                        return existingCategory;
                    })
                    .orElseGet(() -> {
                        Category newCategory = publicationMapper.toCategoryEntity(catDto);
                        return categoryRepository.save(newCategory);
                    });
            categories.add(category);
        }
        return categories;
    }
}
