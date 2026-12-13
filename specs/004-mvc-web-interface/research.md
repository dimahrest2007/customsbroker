# Дослідження: MVC вебінтерфейс позицій декларації

## Залежності та середовище

- **Рішення**: зберегти Java 21, Maven, Guice 7.0.0, SQLite JDBC та JUnit Jupiter, які вже налаштовані в `pom.xml`; додати Javalin 6.x, Jackson Databind і `slf4j-simple`.
- **Обґрунтування**: це відповідає технологічним вимогам задачі та використовує наявні версії/інструменти замість дублювання. Для всіх залежностей зафіксувати сумісні версії у Maven, а Javalin тримати в межах major 6.
- **Альтернативи**: Javalin 7 — відхилено, бо вимога задає версію 6; Javalin bundle — відхилено, бо він включає інші компоненти журналювання/тестування, тоді як задача окремо визначає Jackson і `slf4j-simple`.
- **Джерела**: [Javalin documentation](https://javalin.io/documentation), [Google Guice Getting Started](https://github.com/google/guice/wiki/GettingStarted), [SQLite JDBC](https://github.com/xerial/sqlite-jdbc), [Jackson Databind](https://github.com/FasterXML/jackson-databind), [SLF4J manual](https://www.slf4j.org/manual.html).

## Впровадження залежностей і життєвий цикл сервера

- **Рішення**: `CustomsBrokerDemo` є composition root. Головний Guice `Injector` надає `CustomsBrokerWebServer`; `DeclarationFactory` з задачі 003 отримує `CustomsDeclaration` через дочірній `Injector`. Головний клас створює `CustomsBrokerWebView`, а потім `new CustomsBrokerController(declaration, webView)`, і викликає `webServer.start(controller, 8080)`. Guice прив'язує `CustomsBrokerWebServer` до `JavalinCustomsBrokerWebServer`, `DeclarationItemStorage` до `SqliteDeclarationItemStorage` як `Singleton`, а `Connection` надається як `Singleton`. `CustomsDeclaration` не є Singleton; контролер і вигляд у Guice не прив'язуються.
- **Обґрунтування**: ця композиція використовує чинний механізм створення декларації із задачі 003 і не передає контролер чи вигляд у Guice. Інфраструктурні залежності залишаються керованими Guice, а контролер отримує предметну модель і вигляд явним конструктором.
- **Межа фреймворку**: `CustomsBrokerWebServer` визначає `start(controller, port)` без типів Javalin. Лише `JavalinCustomsBrokerWebServer` залежить від API Javalin.
- **Альтернативи**: зв'язувати контролер або вигляд у Guice, ін'єктувати контролер у вебсервер або розкривати типи Javalin в інтерфейсі сервера — відхилено, бо це суперечить заданому composition root та межі вебфреймворку.

## SQLite та межа транзакцій

- **Рішення**: залишити всі SQL-операції в `SqliteDeclarationItemStorage`; використовувати prepared statements, складений первинний ключ і локальну базу `target/customsbroker.db`. Розширити інтерфейс сховища операціями читання, оновлення й видалення; перевірки домену виконувати до виклику сховища, а in-memory колекцію змінювати лише після успішного збереження.
- **Обґрунтування**: JDBC є наявною інтеграцією, а інтерфейс сховища дозволяє моделі залишатися незалежною від SQL. Ключ `(declaration_number, item_number)` забезпечує унікальність позиції в декларації.
- **Альтернативи**: SQL у моделі/контролері — відхилено FR-011 і конституцією; зовнішня СУБД чи новий ORM — зайві для локального навчального застосунку.

## HTTP, JSON і статичні ресурси

- **Рішення**: Javalin-адаптер оголошує `GET`, `POST`, `PUT`, `DELETE`, перетворює тіло запиту/відповідь через Jackson і віддає вміст `src/main/resources/public`. Контролер не імпортує Javalin; вигляд готує код стану й payload без залежності від HTTP-фреймворку. Невалідний JSON повертає контрольовану відповідь 400.
- **Обґрунтування**: офіційна документація Javalin описує endpoint handlers та налаштування static files; Jackson забезпечує типізований JSON без ручного парсингу.
- **Альтернативи**: ручне складання JSON-рядків і генерація HTML з Java — відхилено на користь Jackson і статичних вебфайлів; CDN/UI-бібліотека — відхилена за вибором розробника.

## Журналювання та перевірка

- **Рішення**: підключити `slf4j-simple` як SLF4J provider для журналу вебсервера; не трактувати логування як відповідь користувачу. Перевіряти модель і сховище через наявний JUnit 5, а HTTP-контракти — інтеграційними тестами проти Javalin на тестовому порту з SQLite in-memory.
- **Обґрунтування**: SLF4J відокремлює API журналу від provider; наявний Maven/Surefire/JUnit стек не потребує додаткового тестового фреймворку.
- **Альтернативи**: прямий `System.out` для роботи сервера — відхилено; лише ручне тестування UI — недостатньо для перевірки статусів і атомарності правил.

## Невизначеності

Технічних невирішених питань не залишилося. Конкретні patch-версії Javalin 6, Jackson Databind та `slf4j-simple` слід узгодити під час виконання із сумісністю наявного Maven-конфігу; користувач не задав цієї деталізації.
