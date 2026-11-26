package ru.habr.hibernate.example.parser;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.habr.hibernate.example.dto.ParsedPublicationDto;

public class MockHabrParser implements HabrParser {

    private static final Logger log = LoggerFactory.getLogger(MockHabrParser.class);
    
    private final AtomicInteger callCount = new AtomicInteger(0);

    @Override
    public List<ParsedPublicationDto> parseArticles() {
        int currentCall = callCount.incrementAndGet();
        log.info("Используется MockHabrParser. Вызов " + currentCall);

        int extraViews = currentCall * 10; 

        ParsedPublicationDto article1 = new ParsedPublicationDto(
                "Как набор грязных хаков добавил мультиплеер в легендарную игру: разбираем архитектуру SAMP",
                LocalDateTime.now().minusDays(2),
                10,
                1500 + extraViews,
                "Осторожно: Эта статья - не просто очередная ретроспектива с воспоминаниями, а конкретный разбор сетевой архитектуры и хаков, благодаря которым стал возможен мультиплеер в GTA аж на 1.000 человек одновременно. Если вам интересен геймдев и то, как работают игры под капотом - статья обязательна к прочтению! GTA: San Andreas запомнилась нам как легендарная игра с немыслимым, по меркам 2004 года, масштабом. В ней был и огромный бесшовный мир, состоящий из трех городов, и массивный автопарк аж из 213 транспортных средств, и длинная интересная история с кучей сайд-активностей, прохождение которых занимает как минимум несколько дней, и даже элементы RPG с базовой прокачкой персонажа. И вот всё в ней было идеально, кроме одного - мультиплеера. Rockstar не успела доделать полноценный режим сетевой игры, оставив лишь подачку в виде локального кооперативного режима на PS2, в котором даже миссии проходить было нельзя. Однако группа моддеров под руководством Kalcor смогла воплотить то, что не удалось сделать Rockstar - реализовать мультиплеер в GTA SA аж на 1.000 человек одновременно. И о том, как им удалось это сделать, я расскажу в рамках сегодняшней статьи!",
                "https://habr.com/images/123.png",
                "https://habr.com/ru/companies/timeweb/articles/1101956/",
                new ParsedPublicationDto.ParsedAuthorDto(
                        "java_guru",
                        "Иван Иванов",
                        new BigDecimal("4.85"),
                        1250
                ),
                List.of(
                        new ParsedPublicationDto.ParsedCategoryDto("java", "Java"),
                        new ParsedPublicationDto.ParsedCategoryDto("databases", "Базы данных")
                ),
                List.of(
                        new ParsedPublicationDto.ParsedCommentDto(
                                "Петя",
                                LocalDateTime.now().minusDays(2),
                                "Крутой пост"
                        )
                )

        );

        ParsedPublicationDto article2 = new ParsedPublicationDto(
                "Жизнь после блокировки: нейронки изменили мою профессию и я не хочу снова работать по-старому",
                LocalDateTime.now().minusHours(5),
                7,
                800 + extraViews,
                "Недавние истории с блокировками от Anthropic заставили меня всерьез задуматься, как я буду работать, если и мой аккаунт отлетит в бан. В мгновение я поймал себя на мысли, насколько сильно изменилась моя инженерная профессия. Прошло всего около года, но я уже вспоминаю прежний уклад своей деятельности, как что-то очень далекое из прошлой жизни. Но самое главное в другом: я осознал, что меня пугает возврат назад...",
                "https://habr.com/images/1234.jpg",
                "https://habr.com/ru/articles/1102092/",
                new ParsedPublicationDto.ParsedAuthorDto(
                        "clean_coder",
                        "Мария Петрова",
                        new BigDecimal("4.92"),
                        3400
                ),
                List.of(
                        new ParsedPublicationDto.ParsedCategoryDto("java", "Java"),
                        new ParsedPublicationDto.ParsedCategoryDto("architecture", "Архитектура")
                ),
                List.of(
                        new ParsedPublicationDto.ParsedCommentDto(
                                "Петя",
                                LocalDateTime.now().minusDays(2),
                                "Крутой пост"
                        )
                )

        );

        return List.of(article1, article2);
    }
}