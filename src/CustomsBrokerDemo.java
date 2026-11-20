public class CustomsBrokerDemo {
    public static void main(String[] args) {
        CommodityCodeRegistry registry = new CommodityCodeRegistry();
        Importer importer = new Importer("IMP-001", "ТОВ «Приклад Імпорт»",
                "import@example.ua", "12345678", "Київ");
        CustomsBroker broker = new CustomsBroker("BRK-001", "Петренко Олена",
                "broker@example.ua", "LB-1001", 0.02);
        CustomsInspector inspector = new CustomsInspector("INS-001", "Коваленко Андрій",
                "inspector@example.ua", "BDG-77", "UA-100");

        runSuccessfulScenario(importer, broker, inspector, registry, false);
        runSuccessfulScenario(importer, broker, inspector, registry, true);
        runIncompletePackageScenario(importer, broker);
        runUnknownCodeScenario(importer, broker, registry);
        runFailedInspectionScenario(importer, broker, inspector, registry);
        runUnpaidScenario(importer, broker, inspector, registry);
        demonstrateTerminalStateProtection();

        System.out.println("\nДЕМОНСТРАЦІЮ ЗАВЕРШЕНО.");
    }

    private static void runSuccessfulScenario(Importer importer, CustomsBroker broker,
                                               CustomsInspector inspector,
                                               CommodityCodeRegistry registry,
                                               boolean withCertificate) {
        String label = withCertificate ? "УСПІШНИЙ СЦЕНАРІЙ ІЗ ПРЕФЕРЕНЦІЄЮ"
                : "ОСНОВНИЙ УСПІШНИЙ СЦЕНАРІЙ";
        System.out.println("\n=== " + label + " ===");

        DocumentPackage pkg = new DocumentPackage("PKG-100",
                "INV-2026-001", "CTR-2026-001", true, withCertificate);
        importer.submitDocuments(broker, pkg);
        boolean packageAccepted = broker.processDocumentPackage(pkg);
        if (!packageAccepted) {
            rejectMessage("Пакет некомплектний");
            return;
        }
        System.out.println("[Пакет] Операція: перевірка комплектності -> Прийнято");

        CustomsDeclaration declaration = broker.createDeclaration(importer, pkg);
        declaration.addItem(new DeclarationItem(1, "Ноутбук", "8471.30.00",
                20000.0, 3.5, "DE"));
        System.out.println("[Декларація] Операція: створення та товарні позиції -> "
                + declaration.getDeclarationNumber() + ", 1 позиція");

        DeclarationItem item = declaration.getItems().get(0);
        boolean codeValid = broker.classifyItem(registry, item);
        if (!codeValid) {
            declaration.updateStatus("Rejected");
            rejectMessage("Недійсний або невідомий код товару");
            return;
        }
        declaration.updateStatus("DeclarationVerified");
        System.out.println("[Класифікація] Операція: перевірка коду " + item.getCommodityCode()
                + " -> Код дійсний");

        double rate = registry.getTariffRate(item.getCommodityCode());
        double duty = withCertificate
                ? declaration.calculateDuties(rate, 0.50)
                : declaration.calculateDuties(rate);
        System.out.println("[Платежі] Операція: розрахунок митних платежів"
                + (withCertificate ? " із пільговою знижкою 50%" : " без преференції")
                + " -> " + duty);

        broker.submitDeclaration(inspector, declaration);
        String inspection = inspector.assignInspection(declaration);
        boolean documentsVerified = inspector.verifyDocuments(declaration);
        if (!documentsVerified) {
            declaration.updateStatus("Rejected");
            rejectMessage("Невдалий митний контроль");
            return;
        }
        System.out.println("[Контроль] Операція: " + inspection + " -> Успішно");

        declaration.markDutiesPaid();
        declaration.updateStatus("DutiesCalculatedAndPaid");
        boolean released = inspector.releaseCargo(declaration);
        System.out.println("[Сплата] Операція: імітована сплата " + duty + " -> Підтверджено");
        System.out.println("[Випуск] Операція: випуск вантажу -> "
                + (released ? "CargoReleased" : "Rejected"));
    }

    private static void runIncompletePackageScenario(Importer importer, CustomsBroker broker) {
        System.out.println("\n=== СЦЕНАРІЙ ВІДМОВИ: НЕПОВНИЙ ПАКЕТ ===");
        DocumentPackage pkg = new DocumentPackage("PKG-200", "", "CTR-200",
                false, false);
        importer.submitDocuments(broker, pkg);
        if (!broker.processDocumentPackage(pkg)) {
            rejectMessage("Неповний пакет: відсутні номер рахунку або пакувальний лист");
        }
    }

    private static void runUnknownCodeScenario(Importer importer, CustomsBroker broker,
                                                CommodityCodeRegistry registry) {
        System.out.println("\n=== СЦЕНАРІЙ ВІДМОВИ: НЕВІДОМИЙ КОД ===");
        DocumentPackage pkg = new DocumentPackage("PKG-300",
                "INV-300", "CTR-300", true, false);
        importer.submitDocuments(broker, pkg);
        CustomsDeclaration declaration = broker.createDeclaration(importer, pkg);
        declaration.addItem(new DeclarationItem(1, "Невідомий товар", "9999.99.99",
                1000.0, 1.0, "XX"));
        if (!declaration.validateCommodityCodes(registry)) {
            declaration.updateStatus("Rejected");
            rejectMessage("Недійсний формат або невідомий код товару");
        }
    }

    private static void runFailedInspectionScenario(Importer importer, CustomsBroker broker,
                                                     CustomsInspector inspector,
                                                     CommodityCodeRegistry registry) {
        System.out.println("\n=== СЦЕНАРІЙ ВІДМОВИ: НЕВДАЛИЙ КОНТРОЛЬ ===");
        DocumentPackage pkg = new DocumentPackage("PKG-400",
                "INV-400", "CTR-400", true, false);
        importer.submitDocuments(broker, pkg);
        CustomsDeclaration declaration = broker.createDeclaration(importer, pkg);
        declaration.updateStatus("DeclarationVerified");
        broker.submitDeclaration(inspector, declaration);
        String inspection = inspector.assignInspection(declaration);
        boolean documentsVerified = inspector.verifyDocuments(declaration);
        System.out.println("[Контроль] Операція: " + inspection
                + " -> " + (documentsVerified ? "Успішно" : "Виявлено невідповідність"));
        if (!documentsVerified) {
            declaration.updateStatus("Rejected");
            rejectMessage("Невдалий митний контроль: декларація не містить товарних позицій");
        }
    }

    private static void runUnpaidScenario(Importer importer, CustomsBroker broker,
                                           CustomsInspector inspector,
                                           CommodityCodeRegistry registry) {
        System.out.println("\n=== СЦЕНАРІЙ ВІДМОВИ: НЕСПЛАТА ===");
        DocumentPackage pkg = new DocumentPackage("PKG-500",
                "INV-500", "CTR-500", true, false);
        importer.submitDocuments(broker, pkg);
        CustomsDeclaration declaration = broker.createDeclaration(importer, pkg);
        declaration.addItem(new DeclarationItem(1, "Коні", "0101.21.00",
                5000.0, 120.0, "PL"));
        declaration.updateStatus("DeclarationVerified");
        broker.submitDeclaration(inspector, declaration);
        if (!inspector.verifyDocuments(declaration)) {
            declaration.updateStatus("Rejected");
            rejectMessage("Невдалий митний контроль");
            return;
        }
        declaration.calculateDuties(registry.getTariffRate("0101.21.00"));

        System.out.println("[Сплата] Операція: імітована сплата -> Непідтверджено");
        boolean released = inspector.releaseCargo(declaration);
        if (!released) {
            declaration.updateStatus("Rejected");
            rejectMessage("Несплата платежів");
        }
    }

    private static void rejectMessage(String reason) {
        System.out.println("[Відмова] Причина: " + reason + " -> Результат Rejected");
    }

    private static void demonstrateTerminalStateProtection() {
        System.out.println("\n=== ПЕРЕВІРКА БЛОКУВАННЯ КІНЦЕВИХ СТАНІВ ===");
        CustomsDeclaration rejected = new CustomsDeclaration("MD-TERMINAL-REJECTED",
                "IMP-001", "BRK-001");
        rejected.updateStatus("DeclarationDrafting");
        rejected.updateStatus("Rejected");
        try {
            rejected.updateStatus("CargoReleased");
        } catch (IllegalStateException ex) {
            System.out.println("[Захист стану] Спроба виходу з Rejected -> Заблоковано");
        }

        CustomsDeclaration released = new CustomsDeclaration("MD-TERMINAL-RELEASED",
                "IMP-001", "BRK-001");
        released.updateStatus("DeclarationDrafting");
        released.updateStatus("DeclarationVerified");
        released.updateStatus("InspectionAssigned");
        released.addItem(new DeclarationItem(1, "Демонстраційний товар", "0101.21.00",
                100.0, 1.0, "UA"));
        released.calculateDuties(0.10);
        released.recordInspectionResult(true);
        released.markDutiesPaid();
        released.updateStatus("DutiesCalculatedAndPaid");
        released.updateStatus("CargoReleased");
        try {
            released.updateStatus("Rejected");
        } catch (IllegalStateException ex) {
            System.out.println("[Захист стану] Спроба виходу з CargoReleased -> Заблоковано");
        }
    }
}
