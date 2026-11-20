public class CustomsBroker extends CustomsParticipant {
    private String licenseNumber;
    private double brokerageFeeRate;

    public CustomsBroker(String id, String name, String contactEmail,
                         String licenseNumber, double brokerageFeeRate) {
        super(id, name, contactEmail);
        this.licenseNumber = licenseNumber;
        this.brokerageFeeRate = brokerageFeeRate;
    }

    @Override
    public boolean processDocumentPackage(DocumentPackage pkg) {
        if (pkg == null) {
            return false;
        }
        return pkg.isValidPackage();
    }

    public CustomsDeclaration createDeclaration(Importer importer, DocumentPackage pkg) {
        CustomsDeclaration declaration = new CustomsDeclaration(
                "MD-" + pkg.getPackageId(), importer.getId(), getId());
        declaration.updateStatus("DeclarationDrafting");
        return declaration;
    }

    public boolean classifyItem(CommodityCodeRegistry registry, DeclarationItem item) {
        if (registry == null || item == null) {
            return false;
        }
        return registry.validateCodeFormat(item.getCommodityCode())
                && registry.containsCode(item.getCommodityCode());
    }

    public void submitDeclaration(CustomsInspector inspector, CustomsDeclaration declaration) {
        declaration.updateStatus("InspectionAssigned");
        System.out.println("[Передача] Операція: декларація " + declaration.getDeclarationNumber()
                + " передана інспектору " + inspector.getName()
                + " -> стан " + declaration.getStatus());
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public double getBrokerageFeeRate() {
        return brokerageFeeRate;
    }
}
