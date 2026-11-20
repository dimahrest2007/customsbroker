# Модель даних і станів

## CustomsParticipant

Абстрактний учасник митних правовідносин. Поля:

- `id: String`
- `name: String`
- `contactEmail: String`

Містить операцію предметної області `processDocumentPackage(DocumentPackage)` та контакти.

## Importer

Роль імпортера. Додаткові поля:

- `taxId: String`
- `companyAddress: String`

Основні операції: подання пакета через `submitDocuments(CustomsBroker, DocumentPackage)`.

## CustomsBroker

Роль брокера. Додаткові поля:

- `licenseNumber: String`
- `brokerageFeeRate: double`

Створює декларацію, перевіряє пакет і товарні позиції, класифікує товар і передає декларацію інспектору.

## CustomsInspector

Роль інспектора. Додаткові поля:

- `badgeNumber: String`
- `customsPostCode: String`

Перевіряє документи, призначає контроль і може випустити вантаж або відхилити декларацію.

## DocumentPackage

Пакет товаросупровідних документів:

- `packageId`
- `invoiceNumber`
- `contractNumber`
- `hasPackingList`
- `hasCertificateOfOrigin`

Обов'язковими ознаками для успішної перевірки є наявність номера рахунку, номера контракту та пакувального листа. Сертифікат походження необов'язковий і змінює розрахунок преференції.

## CustomsDeclaration

Декларація митного оформлення:

- `declarationNumber`
- `importerId`
- `brokerId`
- `status`
- `items: List<DeclarationItem>`
- `totalCustomsValue`
- `totalCalculatedDuty`
- `dutyPaid`

Товари складають строгою композицією в межах декларації. Класифікація і розрахунок виконуються лише для непорожнього набору товарних позицій.

## DeclarationItem

- `itemNumber`
- `description`
- `commodityCode`
- `invoiceValue`
- `netWeightKg`
- `originCountry`

Митна вартість і вага повинні бути додатними; код товару має відповідати демонстраційному формату і реєстру.

## CommodityCodeRegistry

Демонстраційні довідники:

- карта коду до ставок;
- карта коду до необхідних дозволів;
- перевірка формату коду.

Для демонстраційних сценаріїв слід використовувати мінімальний реєстр у вигляді українськомовного навчального набору даних:

| Код УКТЗЕД | Ставка мита | Необхідні дозволи |
|---|---:|---|
| `0101.21.00` | `0.10` (10%) | порожній список |
| `8471.30.00` | `0.05` (5%) | `Відомчий дозвільний документ` |

Допустимий формат коду — вісім цифр із двома крапками в позиціях 4 і 7 за прикладом `0101.21.00`. Код, який відсутній у реєстрі або має некоректний формат, має спричиняти відхилення з зрозумілою причиною. Ставки є навчальними без відношення до чинного митного тарифу.

## Консольний оркестратор

`CustomsBrokerDemo` не є предметною сутністю. Він створює об'єкти, передає залежності та запускає демонстраційні сценарії у передбачуваному порядку.

## Станова модель

Допустимі стани:

1. `DocumentsReceived`
2. `DeclarationDrafting`
3. `DeclarationVerified`
4. `InspectionAssigned`
5. `DutiesCalculatedAndPaid`
6. `CargoReleased`
7. `Rejected`

Перехід до `CargoReleased` дозволений лише з `DutiesCalculatedAndPaid`, після успішного контролю й підтвердження сплати. Перехід із `Rejected` або `CargoReleased` заборонений.
