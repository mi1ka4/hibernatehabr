package ru.habr.hibernate.example.parser.adapter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ru.habr.hibernate.example.dto.ParsedPublicationDto;

/** Преобразует данные внешнего парсера в DTO и проверяет обязательные поля. */
public class HabrParserDtoAdapter {
    private static final Logger log = LoggerFactory.getLogger(HabrParserDtoAdapter.class);
    private static final int MAX_TITLE = 255;

    /**
     * Преобразует публикации, пропуская записи без обязательных полей.
     *
     * @param source публикации внешнего парсера
     * @return список успешно преобразованных публикаций
     */
    public List<ParsedPublicationDto> toDtos(Collection<com.example.lab3.model.Publication> source) {
        List<ParsedPublicationDto> result = new ArrayList<>();
        for (com.example.lab3.model.Publication p : source) {
            ParsedPublicationDto dto = toDto(p);
            if (dto != null) {
                result.add(dto);
            }
        }
        log.info("Адаптер: получено {} публикаций, пригодных для сохранения: {}", source.size(), result.size());
        return result;
    }

    /**
     * Преобразует одну публикацию и укорачивает заголовок до 255 символов при необходимости.
     *
     * @param p публикация внешнего парсера
     * @return DTO публикации или {@code null}, если отсутствует URL, заголовок или ник автора
     */
    public ParsedPublicationDto toDto(com.example.lab3.model.Publication p) {
        if (isBlank(p.getUrl())) {
            log.warn("Пропущена публикация без адреса: '{}'", p.getTitle());
            return null;
        }
        if (isBlank(p.getTitle())) {
            log.warn("Пропущена публикация без названия: {}", p.getUrl());
            return null;
        }
        com.example.lab3.model.Author author = p.getAuthor();
        if (author == null || isBlank(author.getNickname())) {
            log.warn("Пропущена публикация без автора: {}", p.getUrl());
            return null;
        }

        String title = p.getTitle().trim();
        if (title.length() > MAX_TITLE) {
            log.warn("Название длиннее {} символов обрезано: {}", MAX_TITLE, p.getUrl());
            title = title.substring(0, MAX_TITLE);
        }
        return new ParsedPublicationDto(
                title,
                p.getPublishedAt(),
                p.getReadingTimeMinutes() > 0 ? p.getReadingTimeMinutes() : null,
                p.getViews(),
                p.getPreviewText(),
                p.getImageUrl(),
                p.getUrl(),
                toAuthorDto(author),
                toCategoryDtos(p.getHubs()),
                toCommentDtos(p.getComments()));

    }

    private ParsedPublicationDto.ParsedAuthorDto toAuthorDto(com.example.lab3.model.Author a) {
        String name = isBlank(a.getName()) ? a.getNickname() : a.getName().trim();
        BigDecimal rating = a.getRating() == null ? null : BigDecimal.valueOf(a.getRating()).setScale(2, RoundingMode.HALF_UP);
        return new ParsedPublicationDto.ParsedAuthorDto(
                a.getNickname().trim(), name, rating, a.getFollowersCount());
    }

    private List<ParsedPublicationDto.ParsedCategoryDto> toCategoryDtos(List<com.example.lab3.model.Hub> hubs) {
        Map<String, ParsedPublicationDto.ParsedCategoryDto> bySlug = new LinkedHashMap<>();
        if (hubs != null) {
            for (com.example.lab3.model.Hub h : hubs) {
                if (isBlank(h.getSlug()) || isBlank(h.getTitle())) {
                    log.warn("Пропущена рубрика без slug или названия: '{}'", h.getTitle());
                    continue;
                }
                bySlug.putIfAbsent(h.getSlug(),
                        new ParsedPublicationDto.ParsedCategoryDto(h.getSlug(), h.getTitle().trim()));
            }
        }
        return new ArrayList<>(bySlug.values());
    }

    private List<ParsedPublicationDto.ParsedCommentDto> toCommentDtos(List<com.example.lab3.model.Comment> comments){
        List<ParsedPublicationDto.ParsedCommentDto> coms = new ArrayList<>();

        if (comments != null){
            for (com.example.lab3.model.Comment c: comments){
                if (c == null) continue;

                if (isBlank(c.getAuthor()) || isBlank(c.getText()) || c.getPublishedAt() == null) {
                    log.warn("Пропущен некорректный комментарий: нет автора, текста или даты.");
                    continue; 
                }
                // log.info("Комментарий успешно добавлен от {}",c.getAuthor());
                coms.add(
                    new ParsedPublicationDto.ParsedCommentDto(c.getAuthor(),c.getPublishedAt(),c.getText())
                );
            }
        }

        return coms;

    }

    

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}