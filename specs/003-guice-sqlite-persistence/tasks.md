# Tasks: Збереження позицій декларації через SQLite та Guice

**Input**: Документи дизайну з `/specs/003-guice-sqlite-persistence/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/cli.md, quickstart.md

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Перевести наявний Java-прототип на стандартну Maven-структуру

- [X] T001 Створити Maven-каталоги `src/main/java/` і `src/test/java/`; каталог `target/` створює Maven
- [X] T002 [P] Додати Maven-конфігурацію Java 21, Guice 7, SQLite JDBC, JUnit Jupiter і exec-maven-plugin із `mainClass=CustomsBrokerDemo` у `pom.xml`
- [X] T003 Перемістити наявні класи предметної області з `src/*.java` до `src/main/java/*.java`
- [X] T004 Перемістити демонстраційний метод у `src/main/java/CustomsBrokerDemo.java` та перевірити, що Maven-компіляція до змін сховища успішна

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Створити спільну схему залежностей і сховища, без яких неможлива реалізація жодної історії

**⚠️ CRITICAL**: Роботу над історіями можна починати лише після завершення цієї фази

- [X] T005 Створити предметний інтерфейс `DeclarationItemStorage` із методами збереження, читання та очищення у `src/main/java/DeclarationItemStorage.java`
- [X] T006 Створити JDBC-реалізацію сховища та підготовку таблиці зі складеним ключом у `src/main/java/SqliteDeclarationItemStorage.java`
- [X] T007 Створити Guice-модуль батьківського Injector, прив'язку інтерфейсу до реалізації та singleton-надання JDBC-з'єднання у `src/main/java/SqliteDatabaseModule.java`
- [X] T008 Створити модуль параметрів декларації з трьома окремими прив'язками `@Named` у `src/main/java/DeclarationInjectorModule.java`
- [X] T009 Додати окремий клас `StoredDeclarationItem` у `src/main/java/StoredDeclarationItem.java` з полями `declarationNumber` і всіма атрибутами товарної позиції для представлення прочитаного рядка сховища
- [X] T010 Забезпечити створення каталогу `target/` і таблиці `declaration_items` під час підготовки сховища у `src/main/java/SqliteDeclarationItemStorage.java`

**Checkpoint**: Базове сховище, JDBC-з'єднання та модулі Guice готові для розгортання історій

---

## Phase 3: User Story 1 - Запуск із збереженням позицій (Priority: P1) 🎯 MVP

**Goal**: Наявні сценарії зберігають усі товарні позиції поточного запуску у локальному SQLite-файлі без зміни консольних повідомлень

**Independent Test**: Виконати `mvn clean compile exec:java`, перевірити `target/customsbroker.db`, рядки поточного запуску та незмінені україномовні сценарії консолі

### Tests for User Story 1

- [X] T011 [P] [US1] Додати тести схеми та складеного первинного ключа для `declaration_items` у `src/test/java/SqliteDeclarationItemStorageTest.java`
- [X] T012 [P] [US1] Додати тести round-trip усіх атрибутів, очищення та повторного запуску у `src/test/java/SqliteDeclarationItemStorageTest.java`

### Implementation for User Story 1

- [X] T013 [US1] Додати в `src/main/java/CustomsDeclaration.java` анотований `@Inject` конструктор із трьома `@Named` параметрами та `private final DeclarationItemStorage storage`
- [X] T014 [US1] Змінити `src/main/java/CustomsDeclaration.java` так, щоб `addItem()` після локального додавання викликала `storage.saveDeclarationItem(declarationNumber, item)`
- [X] T015 [US1] Видалити або не розширювати `CustomsBroker.createDeclaration()` залежністю від `Injector`; залишити в ньому лише предметну створювальну логіку або замінити виклики на composition root
- [X] T016 [US1] Реалізувати у `CustomsBrokerDemo.java` або невеликому `DeclarationFactory.java` дочірній Injector для `declarationNumber`, `importerId` і `brokerId` та отримання `CustomsDeclaration` через `childInjector.getInstance(...)`
- [X] T017 [US1] [P] Переключити всі місця створення декларацій у `CustomsBrokerDemo.java` на композиційний корінь/фабрику та передавати батьківський `Injector` лише до цієї точки створення
- [X] T018 [US1] Створити один батьківський Injector із `SqliteDatabaseModule` на початку `src/main/java/CustomsBrokerDemo.java`
- [X] T019 [US1] Реалізувати очищення попередніх рядків перед сценаріями та явне переривання помилок у `src/main/java/CustomsBrokerDemo.java`
- [X] T020 [US1] Реалізувати параметризований SQL-запис із транзакційною атомарністю та явним повідомленням помилок у `src/main/java/SqliteDeclarationItemStorage.java`
- [X] T021 [US1] Реалізувати читання всіх рядків із SQLite у `src/main/java/SqliteDeclarationItemStorage.java` для даних поточного запуску

**Checkpoint**: Після успішного запуска є актуальний `target/customsbroker.db`, а таблиця містить рівно позиції поточного набору сценаріїв

---

## Phase 4: User Story 2 - Перегляд збережених позицій у звіті (Priority: P1)

**Goal**: Після сценаріїв програма читає фактичні рядки SQLite та формує безпечну статичну HTML-таблицю

**Independent Test**: Відкрити `target/items-report.html` у браузері й перевірити рядки, порожні комірки та екранування спеціальних символів

### Tests for User Story 2

- [X] T022 [P] [US2] Додати тест екранування HTML-значень у `src/test/java/ItemsReportGeneratorTest.java`
- [X] T023 [P] [US2] Додати тест порожнього набору позицій у `src/test/java/ItemsReportGeneratorTest.java`

### Implementation for User Story 2

- [X] T024 [US2] Створити генератор UTF-8 HTML-звіту за записами сховища у `src/main/java/ItemsReportGenerator.java`
- [X] T025 [US2] Додати таблицю номеру декларації, номера позиції, опису, коду товару, вартості, ваги та країни походження у `src/main/java/ItemsReportGenerator.java`
- [X] T026 [US2] Екранувати текстові значення перед вставкою до HTML та відображати порожні текстові атрибути порожніми комірками у `src/main/java/ItemsReportGenerator.java`
- [X] T027 [US2] Додати зрозуміле повідомлення про відсутність позицій для нульового набору у `src/main/java/ItemsReportGenerator.java`
- [X] T028 [US2] Після демонстраційних сценаріїв прочитати дані через `DeclarationItemStorage` і записати звіт у `target/items-report.html` у `src/main/java/CustomsBrokerDemo.java`
- [X] T029 [US2] Заборонити виклик генератора й створення успішного звіту після помилки читання у `src/main/java/CustomsBrokerDemo.java`

**Checkpoint**: `target/items-report.html` доступний у браузері й відтворює лише прочитані дані локальної БД

---

## Phase 5: User Story 3 - Перевірка межі залежностей (Priority: P2)

**Goal**: Реалізація та UML-документація наочно демонструють Constructor Injection і розмежування предметної області, SQL і звіту

**Independent Test**: Переглянути код і обидві UML-діаграми; підтвердити зв'язок інтерфейсу, модуля, parent/child Injector і отримання декларації через `getInstance(...)`

### Implementation for User Story 3

- [X] T030 [P] [US3] Перевірити й оновити `src/main/java/CustomsDeclaration.java`, щоб у доменному класі не було SQL і залежності лише від `DeclarationItemStorage`
- [X] T031 [P] [US3] Перевірити й оновити `src/main/java/ItemsReportGenerator.java`, щоб генератор не містив SQL і приймав тільки прочитані записи
- [X] T032 [US3] Оновити композицію, інтерфейс сховища, реалізацію, Guice-модулі та Constructor Injection у `docs/class.mmd`
- [X] T033 [US3] Оновити повну послідовність parent Injector, child Injector, прив'язки, `getInstance(...)`, збереження й читання у `docs/sequence.mmd`
- [X] T034 [US3] Додати перевірку повного шляху DI до звітного потоку в документацію коментарями українською мовою у `docs/class.mmd` і `docs/sequence.mmd`

**Checkpoint**: Реалізація й обидві діаграми узгоджено показують Constructor Injection і межі SQL

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Завершити документацію, перевірки й узгодженість усього застосунку

- [X] T035 Оновити кореневий `README.md` призначенням прототипу, вимогами JDK 21 і Maven-командами збирання та запуску
- [X] T036 Додати до `README.md` точні шляхи `target/customsbroker.db` і `target/items-report.html`
- [X] T037 Додати до `README.md` короткий опис Guice-parent/child lifecycle та SQLite-сховища
- [X] T038 Порівняти фактичний консольний вивід із еталонним кореневим `run.log` практичної роботи №2 і перевірити всі україномовні повідомлення у `src/main/java/` на відсутність змін
- [X] T039 [P] Додати або оновити unit-тест для порожнього текстового атрибута товарної позиції у `src/test/java/SqliteDeclarationItemStorageTest.java`
- [X] T040 Перевірити явні повідомлення про помилки підготовки БД, очищення, запису й читання у `src/main/java/SqliteDeclarationItemStorage.java` та точці входу
- [X] T041 Виконати `mvn clean test` і усунути помилки компіляції або тестів
- [X] T042 Виконати `mvn clean compile exec:java` і перевірити створення БД і звіту за `specs/003-guice-sqlite-persistence/quickstart.md`
- [X] T043 Повторно запустити CLI-команду та перевірити очищення попередніх рядків і відсутність дублікатів у звіті
- [X] T044 Перевірити узгодженість шляхів, назв таблиці, назв колонок і файлів у README, UML і контракті CLI
- [X] T045 Додати `target/` до кореневого `.gitignore`, не вилучаючи згенеровані артефакти вручну та не додаючи до репозиторію каталог Maven

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Немає попередніх залежностей; можна починати одразу
- **Foundational (Phase 2)**: Залежить від завершення Setup і блокує всі історії користувача
- **User Stories (Phase 3+)**: Усі залежать від завершення Foundational; за наявності ресурсів можуть виконуватися паралельно після початкової міграції
- **Polish (Final Phase)**: Залежить від бажаних завершених історій користувача

### User Story Dependencies

- **User Story 1 (P1)**: Починається після Foundational; не має залежності від інших історій
- **User Story 2 (P1)**: Починається після Foundational та базового читання сховища з US1, але перевіряється окремо через генератор і тестові записи
- **User Story 3 (P2)**: Починається після появи реалізації Guice і сховища з US1; перевіряється окремо кодом і UML

### Within Each User Story

- Тести сховища й звіту додавати до реалізації відповідної історії
- Модель і інтерфейс — раніше JDBC-реалізації та доменної інтеграції
- Модулі Guice й зв'язування — раніше створення декларацій через Injector
- Основна реалізація — раніше оновлення демонстраційної точки входу
- Кожна історія завершується checkpoint-перевіркою до переходу до наступної

---

## Parallel Opportunities

- Усі задачі Setup, позначені `[P]`, можна виконувати після створення базових каталогів
- У Foundational інтерфейс і модулі плануються окремо, але JDBC-реалізація потребує завершення інтерфейсу
- Tests для US1 і US2 позначені `[P]` і можуть виконуватися паралельно у різних тестових класах
- Після Foundational розробники можуть паралельно працювати над тестами сховища, генератором звіту й UML
- Update `docs/class.mmd` і `docs/sequence.mmd` можна виконувати паралельно у Phase 5

---

## Parallel Example: User Story 1

```text
T011 [P] [US1] Тест складеного ключа у src/test/java/SqliteDeclarationItemStorageTest.java
T012 [P] [US1] Тест round-trip та очищення у src/test/java/SqliteDeclarationItemStorageTest.java
T013 [US1] Constructor Injection у src/main/java/CustomsDeclaration.java
T015 [US1] Сигнатура createDeclaration у src/main/java/CustomsBroker.java
```

## Parallel Example: User Story 2

```text
T022 [P] [US2] Тест екранування у src/test/java/ItemsReportGeneratorTest.java
T023 [P] [US2] Тест порожнього набору у src/test/java/ItemsReportGeneratorTest.java
T024 [US2] Реалізація генератора у src/main/java/ItemsReportGenerator.java
T028 [US2] Інтеграція читання та звіту у src/main/java/CustomsBrokerDemo.java
```

## Parallel Example: User Story 3

```text
T030 [P] [US3] Перевірка межі домену у src/main/java/CustomsDeclaration.java
T031 [P] [US3] Перевірка межі звіту у src/main/java/ItemsReportGenerator.java
T032 [US3] Оновлення docs/class.mmd
T033 [US3] Оновлення docs/sequence.mmd
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Завершити Phase 1: Setup
2. Завершити Phase 2: Foundational
3. Завершити Phase 3: User Story 1
4. Зупинитися й перевірити: локальна БД містить правильні рядки поточного запуску
5. Лише після цього додавати звіт і UML-поліпшення

### Incremental Delivery

1. Завершити Setup та Foundational — отримати мінімальну Maven-інфраструктуру й сховище
2. Додати User Story 1 — перевірити збереження SQLite незалежно
3. Додати User Story 2 — перевірити читання й статичний звіт незалежно
4. Додати User Story 3 — перевірити DI у коді й діаграмах
5. Завершити документацію й cross-cutting перевірки

### Parallel Team Strategy

1. Команда спільно завершує Setup та Foundational
2. Після завершення Foundational:
   - Розробник A: User Story 1 — сховище й сценарії
   - Розробник B: User Story 2 — генератор звіту та його тести
   - Розробник C: User Story 3 — UML і перевірка DI
3. Після перевірки окремих історій об'єднати зміни й виконати повний CLI-сценарій

---

## Notes

- `[P]` означає задачі в різних файлах або з незалежними наборами змін
- `[US1]`, `[US2]` і `[US3]` позначають належність до історії користувача
- Кожен опис задачі містить точний шлях до файлу
- Тести мають перевіряти реальний SQL, екранування, порожній набір і повторний запуск
- Усі SQL-запити мають залишатися тільки у `SqliteDeclarationItemStorage.java`
- Поточні демо-сценарії та україномовні повідомлення консолі не змінювати

## Phase 7: Convergence

- [ ] T046 Уточнити `docs/class.mmd` і `docs/sequence.mmd`, щоб повно показати Constructor Injection: анотований `@Inject` конструктор `CustomsDeclaration`, `final` поле `DeclarationItemStorage`, три `@Named` параметри, надання сервісу через child Injector та повний шлях до збереження і читання для звіту per FR-012 / SC-005 (partial)
