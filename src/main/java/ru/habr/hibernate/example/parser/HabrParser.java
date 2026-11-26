package ru.habr.hibernate.example.parser;

import java.util.List;

import ru.habr.hibernate.example.dto.ParsedPublicationDto;

public interface HabrParser {
    List<ParsedPublicationDto> parseArticles();
}
