package ru.habr.hibernate.example;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import ru.habr.hibernate.example.dto.ParsedPublicationDto;

public class TestData {
    public static ParsedPublicationDto dto(
        String url, String title, int views, String rating,
        String nickname, String slug) {
        var date = LocalDateTime.of(2025, 2, 3, 10, 0);
        return new ParsedPublicationDto(
                title, date, 5, views, "Анонс",
                "https://example.test/cover.png", url,
                new ParsedPublicationDto.ParsedAuthorDto(
                        nickname, "Автор", new BigDecimal(rating), 100),
                List.of(new ParsedPublicationDto.ParsedCategoryDto(slug, "Рубрика")),
                List.of(new ParsedPublicationDto.ParsedCommentDto(
                        "reader", date.plusHours(1), "Комментарий")));
        }
}
