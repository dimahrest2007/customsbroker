public class CustomsInspector extends CustomsParticipant {
    private String badgeNumber;
    private String customsPostCode;

    public CustomsInspector(String id, String name, String contactEmail,
                            String badgeNumber, String customsPostCode) {
        super(id, name, contactEmail);
        this.badgeNumber = badgeNumber;
        this.customsPostCode = customsPostCode;
    }

    @Override
    public boolean processDocumentPackage(DocumentPackage pkg) {
        return pkg != null && pkg.isValidPackage();
    }

    public String assignInspection(CustomsDeclaration declaration) {
        return "Документальний контроль";
    }

    public boolean verifyDocuments(CustomsDeclaration declaration) {
        boolean passed = declaration != null
                && declaration.getItems().size() > 0
                && !declaration.getItems().isEmpty();
        if (declaration != null) {
            declaration.recordInspectionResult(passed);
        }
        return passed;
    }

    public boolean releaseCargo(CustomsDeclaration declaration) {
        if (declaration == null
                || !declaration.areDutiesCalculated()
                || !declaration.isInspectionPassed()
                || !declaration.isDutyPaid()) {
            return false;
        }
        if (!"DutiesCalculatedAndPaid".equals(declaration.getStatus())) {
            return false;
        }
        declaration.updateStatus("CargoReleased");
        return true;
    }

    public String getBadgeNumber() {
        return badgeNumber;
    }

    public String getCustomsPostCode() {
        return customsPostCode;
    }
}
