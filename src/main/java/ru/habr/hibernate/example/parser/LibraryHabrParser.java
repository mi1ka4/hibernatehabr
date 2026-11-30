package ru.habr.hibernate.example.parser;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.lab3.habr.HabrFeedLoader;

import ru.habr.hibernate.example.dto.ParsedPublicationDto;
import ru.habr.hibernate.example.parser.adapter.HabrParserDtoAdapter;

/** Загружает публикации Хабра через библиотеку parselink и преобразует их в DTO проекта. */
public class LibraryHabrParser implements HabrParser {
    private static final Logger log = LoggerFactory.getLogger(LibraryHabrParser.class);

    private final int fromPage;
    private final int toPage;
    private final int threads;
    private final HabrParserDtoAdapter adapter = new HabrParserDtoAdapter();

    /**
     * Задаёт параметры загрузки страниц ленты.
     *
     * @param fromPage номер первой страницы
     * @param toPage номер последней страницы
     * @param threads число потоков, передаваемое загрузчику
     */
    public LibraryHabrParser(int fromPage, int toPage, int threads) {
        this.fromPage = fromPage;
        this.toPage = toPage;
        this.threads = threads;
    }

    @Override
    public List<ParsedPublicationDto> parseArticles() {
        log.info("Используется библиотека parselink: страницы {}–{}", fromPage, toPage);
        return adapter.toDtos(HabrFeedLoader.load(fromPage, toPage, threads));
    }
}