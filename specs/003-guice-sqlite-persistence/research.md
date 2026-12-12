# Дослідження: Збереження позицій декларації через SQLite та Guice

## R-001. Структура та компіляція Maven

- **Рішення**: Перенести чинні класи до `src/main/java/`, тести до `src/test/java/`, описати проєкт у кореневому `pom.xml` і компілювати із `maven.compiler.release=21`.
- **Обґрунтування**: Стандартна структура автоматично розпізнається Maven без додаткового налаштування; явна release-версія обмежує API та байткод цільовою платформою.
- **Альтернативи**: Налаштувати нестандартний `src/` як source root відхилено, бо це зберігало б нестандартність без користі. Міграція пакетів не потрібна для виконання вимог і створила б зайві зміни.
- **Джерела**: [Maven Standard Directory Layout](https://maven.apache.org/guides/introduction/introduction-to-the-standard-directory-layout.html); [Maven Compiler Plugin — `--release`](https://maven.apache.org/plugins/maven-compiler-plugin/examples/set-compiler-release.html).

## R-002. Guice та життєвий цикл залежностей

- **Рішення**: Застосувати один Guice-модуль, який прив'язує `DeclarationItemStorage` до `SqliteDeclarationItemStorage` і надає JDBC `Connection`. У `CustomsDeclaration` використати `private final DeclarationItemStorage storage` та `@Inject`-конструктор. Точку входу створити через `Guice.createInjector(...)`, а декларацію отримати через `injector.getInstance(CustomsDeclaration.class)`.
- **Обґрунтування**: Інтерфейс із constructor injection відділяє домен від JDBC-реалізації та робить надання залежності явним. Один інжектор на запуск забезпечує спільне з'єднання для пов'язаних операцій.
- **Альтернативи**: Створення JDBC-сервісу в доменному класі, статична фабрика або Service Locator порушують специфікацію й Конституцію. `Injector` не передається в `CustomsBroker`; його створення й `getInstance(...)` залишаються в composition root. Окремий контейнер для кожного класу не потрібен.
- **Джерела**: [Google Guice Getting Started](https://github.com/google/guice/wiki/GettingStarted); [Google Guice — Constructor Injection](https://github.com/google/guice/wiki/Injections).

## R-003. SQLite/JDBC і модель збереження

- **Рішення**: Використати Xerial `sqlite-jdbc` із URL локальної БД `jdbc:sqlite:target/customsbroker.db`; забезпечити створення `target` і таблиці під час запуску. Усі операції SQL розмістити в `SqliteDeclarationItemStorage`; параметри передавати через `PreparedStatement`, ресурси JDBC закривати через try-with-resources. Таблиця має складений `PRIMARY KEY (declaration_number, item_number)`.
- **Обґрунтування**: SQLite є локальним файлом без окремого сервера; JDBC-драйвер надає стандартний API. Складений ключ забезпечує саме ту унікальність, яку вимагає специфікація, на рівні бази даних.
- **Альтернативи**: In-memory колекція не забезпечує стійкого збереження; окрема БД-система порушує автономність; сурогатний ключ не гарантує унікальність пари.
- **Джерела**: [Xerial SQLite JDBC](https://github.com/xerial/sqlite-jdbc); [SQLite CREATE TABLE — composite primary keys](https://www.sqlite.org/lang_createtable.html).

## R-004. Очищення, запис і помилки

- **Рішення**: Після ініціалізації схеми, але до демонстрацій, видаляти всі попередні рядки. Запис позицій огортати транзакцією на декларацію/набір позицій, а SQL-помилки передавати вгору як явні помилки виконання з причиною. Читання виконувати після сценаріїв із бази, не з оперативної копії.
- **Обґрунтування**: Це забезпечує режим «лише поточний запуск», атомарність набору рядків і відповідність джерела даних у звіті фактичному вмісту БД. Помилка не перетворюється на порожній список або успішний звіт.
- **Альтернативи**: Upsert/накопичення між запусками суперечать FR-015; поелементні часткові commit-и можуть залишити неповний набір; приховане ігнорування помилок заборонене вимогою FR-014.

## R-005. HTML-звіт

- **Рішення**: Винести побудову статичної сторінки в окремий генератор, записувати UTF-8 у `target/items-report.html`, екранувати всі значення, що вставляються до HTML-тексту, і відображати порожній набір зрозумілим повідомленням.
- **Обґрунтування**: Контекстне екранування HTML-тексту не дозволяє значенням полів інтерпретуватися як розмітка; UTF-8 зберігає українські назви. Генератор не містить SQL і приймає вже прочитані записи.
- **Альтернативи**: Шаблонний вебфреймворк або сервер не потрібні для статичного файлу; вставлення значень без екранування порушує FR-012 до звіту та створює XSS-подібне виконання розмітки.
- **Джерело**: [OWASP Cross Site Scripting Prevention Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Cross_Site_Scripting_Prevention_Cheat_Sheet.html).

## R-006. Перевірки

- **Рішення**: Додати вузькі JUnit Jupiter-тести для сховища (схема/ключ, очищення й round-trip) та генератора (екранування й порожній звіт); повний запуск перевіряти Maven CLI-командою.
- **Обґрунтування**: Тести на in-memory SQLite швидко перевіряють реальні JDBC/SQL операції без залежності від файлу `target` та попереднього стану машини; CLI-перевірка виявляє проблеми Guice wiring і шляху до файлів.
- **Альтернативи**: Лише ручна перевірка не гарантує унікальності ключа чи HTML-екранування; зовнішня тестова БД суперечить локальній моделі.
- **Джерела**: [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/); [Xerial SQLite JDBC](https://github.com/xerial/sqlite-jdbc).

## R-007. Ієрархія Guice Injector та параметри декларації

- **Рішення**: Створити батьківський `Injector` із `SqliteDatabaseModule`, який прив'язує сервіс збереження та надає єдине JDBC-з'єднання зі scope `@Singleton`. Для кожної декларації створювати дочірній Injector через `createChildInjector(...)`; дочірній модуль прив'язує `declarationNumber`, `importerId` і `brokerId` як три окремі `String`-прив'язки з `@Named`. Декларацію отримувати через дочірній `injector.getInstance(CustomsDeclaration.class)` у composition root `CustomsBrokerDemo` або окремій `DeclarationFactory`.
- **Обґрунтування**: Guice може надати з дочірнього Injector залежності, успадковані від батьківського Injector, а модуль дитини додає контекстні значення саме для однієї декларації. Розділення на іменовані прив'язки знімає неоднозначність трьох параметрів одного типу; батьківська singleton-прив'язка зберігає єдине JDBC-з'єднання для всіх декларацій запуску.
- **Вплив на створення декларації**: `CustomsBroker` не приймає й не зберігає `Injector`. Композиційний корінь обчислює номер декларації, ID імпортера й ID брокера, створює child injector із модулем цих трьох іменованих значень і отримує декларацію через `childInjector.getInstance(...)`; потім викликає предметну операцію переходу до `DeclarationDrafting`. Наявний метод `CustomsBroker.createDeclaration(importer, pkg)` може залишитися предметним або не використовуватися у CLI-фабриці. Кожен виклик створює окремий child injector, але використовує батьківські зв'язки сховища та єдине JDBC-з'єднання.
- **Альтернативи**: Передавати значення через некваліфіковані `String`-прив'язки неможливо через однаковий тип; створювати декларацію через `new` суперечить вимозі DI; створювати новий parent injector або нове JDBC-з'єднання для кожної декларації порушило б обраний спільний lifecycle.
- **Джерела**: [Google Guice — Getting Started](https://github.com/google/guice/wiki/GettingStarted); [Google Guice Injector API](https://google.github.io/guice/api-docs/7.0.0/javadoc/com/google/inject/Injector.html); [Google Guice `@Named` API](https://google.github.io/guice/api-docs/7.0.0/javadoc/com/google/inject/name/Named.html).
