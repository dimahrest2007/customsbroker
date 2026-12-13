# План реалізації: MVC вебінтерфейс позицій митної декларації

**Гілка**: `004-mvc-web-interface` | **Дата**: 2026-12-13 | **Специфікація**: [spec.md](spec.md)

**Вхідні дані**: Специфікація функції `specs/004-mvc-web-interface/spec.md`.

## Підсумок

Додати до наявного Maven-застосунку локальний MVC вебінтерфейс для перегляду й CRUD-операцій з позиціями декларації `UA-DECL-2026-001`. Javalin 6 прийматиме HTTP-запити й обслуговуватиме статичні файли з `src/main/resources/public`; Google Guice надаватиме головному класу вебсервер і залежності інфраструктури. `CustomsBrokerDemo` отримуватиме `CustomsDeclaration` через наявну `DeclarationFactory` з задачі 003, створюватиме вигляд і контролер та запускатиме сервер. Модель залишатиметься відповідальною за предметні перевірки, а SQL — у `SqliteDeclarationItemStorage`. JSON оброблятиметься Jackson, журналювання вебсервера — через `slf4j-simple`. Для сторінки використовуються власні HTML, CSS і JavaScript без зовнішньої бібліотеки.

## Технічний контекст

**Мова та версія**: Java 21 (Maven `maven.compiler.release=21`).

**Основні залежності**: наявні Google Guice 7.0.0 та SQLite JDBC; додати Javalin 6.x, `jackson-databind` і `slf4j-simple`. Зберегти сумісність залежностей Javalin 6 та Java 21; не переходити на Javalin 7.

**Зберігання**: локальний файл SQLite `target/customsbroker.db`; наявна таблиця `declaration_items` з первинним ключем `(declaration_number, item_number)`. Розширити `DeclarationItemStorage` для читання, виправлення й видалення позицій, не переносячи SQL в інші шари.

**Тестування**: наявний JUnit Jupiter 5.11.4 та Maven Surefire; модульні тести моделі й сховища та інтеграційні перевірки HTTP/JSON. Для ізольованих перевірок SQLite використовувати тимчасову/in-memory базу, для вебперевірок — тестовий порт або порт, призначений тестовому серверу.

**Цільова платформа**: JRE 21; локальний вебсервер на `localhost:8080`; сучасний браузер.

**Тип проєкту**: один Maven-проєкт Java з вбудованим HTTP-сервером та статичним вебінтерфейсом.

**Цілі продуктивності**: локальні CRUD-операції для однієї декларації; окремих показників пропускної здатності або затримки специфікація не задає.

**Обмеження**: робота без зовнішніх серверів; єдина декларація `UA-DECL-2026-001`; усі зміни перевіряє модель і зберігає SQLite-сховище; Javalin ізольовано в реалізації вебсервера; статичні ресурси — лише з `src/main/resources/public`; українські тексти; жодної консольної взаємодії чи зовнішньої CSS/JS-бібліотеки.

**Масштаб**: одна декларація та її позиції; одна сторінка таблиці й форма додавання/виправлення; чотири API-маршрути.

## Перевірка конституції

| Принцип | Оцінка |
|---|---|
| I. Мінімальна складність | Дотримано: один Maven-застосунок, одна сторінка, без додаткового UI-фреймворку. |
| II. Єдина відповідальність | Дотримано: модель перевіряє правила, сховище виконує SQL, контролер координує модель і вигляд, сервер адаптує HTTP. |
| III. Імітація зовнішніх операцій | Не зачіпається: інтеграції з зовнішніми системами не додаються. |
| IV. Вебзапуск і локальний сервер | Дотримано: Maven запускає Javalin на порту 8080, SQLite залишається локальною. |
| V. MVC, Guice та межі SQL | Дотримано: Guice зв'язує інтерфейси; SQL залишається в сховищі; Javalin ізольовано в адаптері сервера. |
| VI. Мова коду й інтерфейсу | Дотримано: ідентифікатори коду англійською, повідомлення й документація українською. |
| VII. Текстові UML-діаграми | Не зачіпається: нова діаграма не потрібна для цього плану. |
| VIII. Україномовні специфікації | Дотримано: план і всі артефакти дизайну українською. |

**Ворота до дослідження**: порушень немає.

## Структура проєкту

```text
specs/004-mvc-web-interface/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── contracts/
    └── customsbroker-api.md

src/main/java/
├── CustomsDeclaration.java                 # розширити для завантаження та CRUD позицій
├── DeclarationItem.java                    # зберегти доменну сутність і правила
├── StoredDeclarationItem.java              # зберегти проєкцію рядка сховища
├── DeclarationItemStorage.java             # розширити операціями сховища
├── SqliteDeclarationItemStorage.java       # реалізувати CRUD у SQLite
├── SqliteDatabaseModule.java               # налаштувати Guice-прив'язки інфраструктури
├── DeclarationFactory.java                 # наявна фабрика з задачі 003; створює декларацію
├── CustomsBrokerController.java            # новий: координація моделі та вигляду
├── CustomsBrokerWebView.java               # новий: результати та payload відповіді
├── DeclarationItemRequest.java             # новий: типізоване тіло API та мапінг у модель
├── CustomsBrokerWebServer.java             # новий: незалежний від Javalin інтерфейс сервера
├── JavalinCustomsBrokerWebServer.java      # новий: маршрути, Jackson, статичні ресурси
└── CustomsBrokerDemo.java                  # змінити: composition root і запуск сервера

src/main/resources/public/
├── index.html
├── script.js
└── style.css

src/test/java/
├── CustomsDeclarationTest.java
├── SqliteDeclarationItemStorageTest.java
└── JavalinCustomsBrokerWebServerTest.java
```

Фактичний проєкт використовує класи Java у корені `src/main/java` без оголошених пакетів; у межах цієї задачі зберегти чинну структуру й не виконувати масове переміщення класів. Видалити `ItemsReportGenerator.java`, його виклики та застарілий тест, як вимагає FR-013. Параметр `exec-maven-plugin` має запускати клас, який тепер піднімає сервер, без попереднього демо-сценарію.

**Рішення щодо структури**: розширити наявний однопроєктний Maven-застосунок; не створювати окремі `backend/` або `frontend/`.

## Прив'язки Google Guice

| Прив'язка / життєвий цикл | Рішення |
|---|---|
| `CustomsBrokerWebServer` → `JavalinCustomsBrokerWebServer` | Прив'язати в модулі Guice; реалізація інфраструктури. |
| `DeclarationItemStorage` → `SqliteDeclarationItemStorage` | Прив'язати в модулі Guice як `Singleton`; інфраструктура. |
| `Connection` | Надавати як `Singleton`; інфраструктура. |
| `CustomsDeclaration` | Не оголошувати `Singleton`; це об'єкт предметної області, який головний клас отримує через дочірній `Injector` з наявної `DeclarationFactory` задачі 003. |
| `CustomsBrokerController` | Не прив'язувати в Guice; `CustomsBrokerDemo` створює через `new CustomsBrokerController(declaration, webView)`. |
| `CustomsBrokerWebView` | Не прив'язувати в Guice; `CustomsBrokerDemo` створює напряму. |

`CustomsBrokerDemo` отримує `CustomsBrokerWebServer` з `Injector` і викликає `start(controller, 8080)`. Параметр `controller` та сигнатура `CustomsBrokerWebServer` не містять типів Javalin; Javalin API використовується лише в `JavalinCustomsBrokerWebServer`.

## Обов'язки класів

| Шар | Клас | Обов'язок |
|---|---|---|
| Модель | `CustomsDeclaration` | Перевіряти предметні правила, координувати CRUD позицій і підтримувати узгодженість колекції зі сховищем. |
| Модель | `DeclarationItem` | Представляти позицію декларації та її атрибути. |
| Інфраструктура | `DeclarationItemStorage` | Визначати незалежні від SQLite операції збереження позицій. |
| Інфраструктура | `StoredDeclarationItem` | Представляти прочитаний рядок збереження разом із номером декларації. |
| Інфраструктура | `SqliteDeclarationItemStorage` | Виконувати SQL CRUD-операції з позиціями в SQLite. |
| Інфраструктура | `SqliteDatabaseModule` | Налаштовувати Guice-прив'язки сховища та Singleton-з'єднання SQLite. |
| Інфраструктура | `DeclarationFactory` | Створювати декларацію через дочірній `Injector`, як у задачі 003. |
| Інфраструктура | `DeclarationInjectorModule` | Налаштовувати дочірній `Injector` для створення декларації в механізмі задачі 003. |
| Вигляд | `CustomsBrokerWebView` | Формувати HTTP-статус і payload успішної відповіді або відмови без залежності від Javalin. |
| Інфраструктура | `DeclarationItemRequest` | Відображати JSON тіла запиту на поля, що передаються моделі. |
| Контролер | `CustomsBrokerController` | Координувати операції декларації та передавати результати вигляду; не залежати від Javalin і не містити SQL. |
| Інфраструктура | `CustomsBrokerWebServer` | Визначати запуск сервера через `start(controller, port)` без типів Javalin. |
| Інфраструктура | `JavalinCustomsBrokerWebServer` | Реалізувати маршрути, HTTP/JSON-адаптацію та статичні файли за допомогою Javalin і Jackson. |
| Інфраструктура | `CustomsBrokerDemo` | Бути composition root: отримати декларацію з `DeclarationFactory`, створити вигляд і контролер, отримати сервер з Guice та запустити його. |

## Етап 0: дослідження

Рішення, обмеження сумісності та розглянуті альтернативи зафіксовані в [research.md](research.md). Невизначених пунктів, що блокують дизайн, не залишилося.

## Етап 1: модель і контракти

- Описати декларацію, позицію та збережене представлення даних у [data-model.md](data-model.md).
- Зафіксувати HTTP/JSON-контракт у [contracts/customsbroker-api.md](contracts/customsbroker-api.md).
- Навести сценарій збірки, запуску й наскрізної перевірки у [quickstart.md](quickstart.md).
- Після дизайну повторно перевірити конституцію: порушень немає; SQL, бізнес-правила, HTTP і UI мають окремі межі.

## Критерії готовності плану

- Технічний контекст узгоджений зі специфікацією та наявним Maven/JUnit/SQLite-проєктом.
- Контракти визначають методи, шляхи, поля JSON і коди стану всіх CRUD-операцій.
- Послідовність тестування охоплює позитивні сценарії, валідацію, відсутню позицію, заборонений стан і збереження даних.
