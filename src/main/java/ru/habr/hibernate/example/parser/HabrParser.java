package ru.habr.hibernate.example.parser;

import java.util.List;

import ru.habr.hibernate.example.dto.ParsedPublicationDto;

/** Источник данных о публикациях Хабра для синхронизации. */
public interface HabrParser {
    /**
     * Получает данные публикаций для одного цикла синхронизации.
     *
     * @return полученные публикации или пустой список, если данных нет
     */
    List<ParsedPublicationDto> parseArticles();
}
