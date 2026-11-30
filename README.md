# Лабораторная работа № 5. Тестирование проекта с БД

Приложение загружает публикации Хабра и сохраняет их через Hibernate. Цель работы — проверить преобразование данных, запись и обновление публикаций, откат транзакций и повторные запуски синхронизации после сбоя.

- [Исходный код на GitHub](https://github.com/mi1ka4/hibernatehabr)
- Покрытие тестами: [Открыть отчёт JaCoCo](https://mi1ka4.github.io/hibernatehabr/)
- Полная документация: [Открыть Javadoc](https://mi1ka4.github.io/hibernatehabr/apidocs/)
- [Запуски Java CI на GitHub](https://github.com/mi1ka4/hibernatehabr/actions/workflows/ci.yml)

## Структура проекта

```text
hibernatehabr/
├── .github/
│   └── workflows/
│       └── ci.yml
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/ru/habr/hibernate/example/
    │   │   ├── Main.java
    │   │   ├── dto/
    │   │   ├── entity/
    │   │   ├── mapper/
    │   │   ├── parser/
    │   │   │   └── adapter/
    │   │   ├── repository/
    │   │   └── service/
    │   │       └── utils/
    │   └── resources/
    │       ├── hibernate.cfg.xml
    │       ├── hibernate-postgres.cfg.xml
    │       └── logback.xml
    └── test/
        ├── java/
        │   ├── resources/
        │   │   ├── hibernate.cfg.xml
        │   │   └── hibernate-postgres.cfg.xml
        │   └── ru/habr/hibernate/example/
        │       ├── TestData.java
        │       ├── integration/
        │       │   ├── HabrSyncIntegrationTest.java
        │       │   └── README.md
        │       ├── mapper/
        │       │   ├── ArticleMapperTest.java
        │       │   └── README.md
        │       ├── parser/
        │       │   ├── HabrParserTest.java
        │       │   └── README.md
        │       ├── scheduler/
        │       │   ├── HabrSyncSchedulerTest.java
        │       │   └── README.md
        │       └── service/
        │           ├── HabrSyncServiceTest.java
        │           └── README.md
        └── resources/
            └── parser/
                ├── author.html
                ├── comment.html
                └── feed.html
```

- `src/main/java` содержит приложение, маппер, сервис синхронизации, репозитории и сущности.
- `src/main/resources` содержит конфигурации Hibernate для H2 и PostgreSQL.
- `src/test/java` содержит тестовые классы и общий генератор DTO `TestData`.
- `src/test/resources/parser` содержит сохранённые HTML-страницы ленты, профиля автора и комментариев.
- `.github/workflows/ci.yml` описывает тестирование, сбор отчёта покрытия и публикацию на GitHub Pages.

## Сценарии

| Тестовый класс | Что проверяется | Сценарии |
|---|---|---:|
| [ArticleMapperTest](src/test/java/ru/habr/hibernate/example/mapper/README.md) | Создание публикации и обновление её полей | 2 |
| [HabrSyncServiceTest](src/test/java/ru/habr/hibernate/example/service/README.md) | Вставка, обновление и обработка ошибки через моки Mockito | 3 |
| [HabrSyncIntegrationTest](src/test/java/ru/habr/hibernate/example/integration/README.md) | Запись, повторная синхронизация, откат и `HashSet` на H2 | 4 |
| [HabrSyncSchedulerTest](src/test/java/ru/habr/hibernate/example/scheduler/README.md) | Интервал запуска и продолжение работы после сбоя | 2 |
| [HabrParserTest](src/test/java/ru/habr/hibernate/example/parser/README.md) | Разбор сохранённых HTML-страниц и пустой ленты | 2 |

## Ход тестирования

1. Модульные тесты маппера проверяют поля и связи объектов в памяти. Тесты сервиса подменяют Hibernate и репозитории моками, чтобы проверить вызовы сохранения, фиксации и отката транзакции.
2. Интеграционные тесты создают отдельную базу H2 для каждого сценария. После вызова сервиса тесты читают данные в новой транзакции и сравнивают количество строк, ID и значения полей.
3. Тесты планировщика запускают задачи в отдельном потоке и ожидают нужного события через `CountDownLatch`. Тесты парсера загружают HTML из ресурсов и подменяют HTTP-вызовы.

Для запуска полного набора с формированием отчёта используется JDK 25 и Maven.

```shell
mvn -B -DfailIfNoTests=true clean verify
```

Surefire сохраняет результаты тестов в `target/surefire-reports`, JaCoCo создаёт HTML-отчёт в `target/site/jacoco/index.html`. Для оценки покрытия строк используется общий счётчик `LINE` из `target/site/jacoco/jacoco.xml`. Процент равен отношению покрытых строк к сумме покрытых и пропущенных.

GitHub Actions запускает Maven по `push`, `pull_request` или вручную. Перед сборкой workflow устанавливает `parselink` из отдельного репозитория. При успешном запуске в `main` отчёт покрытия и Javadoc публикуются на GitHub Pages.

## Результаты тестирования

Контрольный локальный запуск от 30 ноября 2026 года выполнен на JDK 25 через JUnit ConsoleLauncher с агентами Mockito и JaCoCo 0.8.13. Использованы скомпилированные классы из `target/classes` и `target/test-classes`. Все 13 тестов прошли, пропущенных и упавших тестов нет.

![Отчёт покрытия JaCoCo](images_readme/report.jpg)

JaCoCo измеряет покрытие классов приложения из `target/classes`. Библиотека `parselink` используется в тесте сохранённых страниц как внешняя зависимость. Её классы не входят в расчёт покрытия приложения.



# Запуск проекта

Для запуска нужны JDK 25, Maven 3.9+, Git, работающий PostgreSQL и доступ к Хабру.

## 1. Скачать репозитории и собрать парсер

Выполни команды из папки, в которой будут лежать оба репозитория. Сборка `parselink` установит зависимость `com.example.lab3:parselink:1.0.0` в локальный репозиторий Maven.

```shell
git clone https://github.com/mi1ka4/hibernatehabr.git
git clone https://github.com/mi1ka4/parselink.git
mvn -f parselink/pom.xml -DskipTests install
cd hibernatehabr
```

## 2. Подготовить PostgreSQL

Запусти PostgreSQL и создай базу `habrdb`. Если `psql` установлен, выполни команду и введи пароль локального пользователя `postgres`.

Укажи параметры своего PostgreSQL в [hibernate-postgres.cfg.xml](src/main/resources/hibernate-postgres.cfg.xml). При запуске Hibernate создаст или обновит таблицы в этой базе.

## 3. Запустить синхронизацию

Из корня `hibernatehabr` выполни команду ниже. В IDE можно запустить метод `main()` класса `ru.habr.hibernate.example.Main`.

```shell
mvn compile org.codehaus.mojo:exec-maven-plugin:3.6.4:java "-Dexec.mainClass=ru.habr.hibernate.example.Main"
```

Приложение сразу запускает первый цикл. `LibraryHabrParser` загружает первую страницу ленты Хабра в одном потоке, а сервис синхронизации сохраняет новые публикации и обновляет существующие в PostgreSQL. Следующий цикл начинается через 10 минут после завершения предыдущего. Для остановки нажми `Ctrl+C`.