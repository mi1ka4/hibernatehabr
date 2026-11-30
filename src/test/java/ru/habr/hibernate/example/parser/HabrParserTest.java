package ru.habr.hibernate.example.parser;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

import com.example.lab3.parser.HttpFetcher;

import ru.habr.hibernate.example.parser.adapter.HabrParserDtoAdapter;

class HabrParserTest {
    private static final String FEED_URL = "https://habr.com/ru/articles/page2/";
    private static final String ARTICLE_URL = "https://habr.com/ru/articles/1114140/";
    private static final String AUTHOR_URL = "https://habr.com/ru/users/LoosyPine/";
    private static final String COMMENTS_URL = ARTICLE_URL + "comments/";

    @Test
    void parsesSavedPages() throws IOException {
        var feed = readHtml("feed.html", FEED_URL);
        for (var card : feed.select("article.tm-articles-list__item")) {
            var link = card.selectFirst("a.tm-title__link");
            if (link == null || !ARTICLE_URL.equals(link.absUrl("href"))) 
                card.remove();
            
        }

        var pages = Map.of(
                AUTHOR_URL, readHtml("author.html", AUTHOR_URL),
                COMMENTS_URL, readHtml("comment.html", COMMENTS_URL));

        try (var http = mockStatic(HttpFetcher.class)) {
            http.when(() -> HttpFetcher.get(anyString())).thenAnswer(call -> {
                String url = call.getArgument(0);
                var page = pages.get(url);
                assertNotNull(page, () -> "Нет сохранённого HTML для " + url);
                return page;
            });

            var parsed = new com.example.lab3.habr.HabrParser().Parse(feed);
            var publications = new HabrParserDtoAdapter().toDtos(parsed);

            assertEquals(1, publications.size());
            var article = publications.getFirst();
            assertEquals(1, article.comments().size());
            var comment = article.comments().getFirst();

            assertAll(
                    () -> assertEquals(ARTICLE_URL, article.fullTextUrl()),
                    () -> assertEquals("Убийца vGPU. Andromeda rGPU — удалённый рендер 3D игр и CAD",
                            article.title()),
                    () -> assertEquals("LoosyPine", article.author().nickname()),
                    () -> assertEquals("Максим", article.author().name()),
                    () -> assertEquals("razoryoutub", comment.author()),
                    () -> assertTrue(comment.text().contains("появилась недавно vulkan api")),
                    () -> assertNotNull(comment.publishedAt()));
            http.verify(() -> HttpFetcher.get(AUTHOR_URL));
            http.verify(() -> HttpFetcher.get(COMMENTS_URL));
        }
    }

    @Test
    void handlesEmptyFeed() {
        var feed = Jsoup.parse("<main><p>Публикаций нет</p></main>", FEED_URL);

        try (var http = mockStatic(HttpFetcher.class)) {
            var parsed = new com.example.lab3.habr.HabrParser().Parse(feed);

            assertTrue(parsed.isEmpty());
            http.verifyNoInteractions();
        }
    }

    private static Document readHtml(String fileName, String baseUrl) throws IOException {
        var path = "/parser/" + fileName;
        try (var input = HabrParserTest.class.getResourceAsStream(path)) {
            assertNotNull(input, () -> "Не найден тестовый ресурс " + path);
            return Jsoup.parse(input, StandardCharsets.UTF_8.name(), baseUrl);
        }
    }
}
