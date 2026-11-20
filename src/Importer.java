public class Importer extends CustomsParticipant {
    private String taxId;
    private String companyAddress;

    public Importer(String id, String name, String contactEmail, String taxId, String companyAddress) {
        super(id, name, contactEmail);
        this.taxId = taxId;
        this.companyAddress = companyAddress;
    }

    @Override
    public boolean processDocumentPackage(DocumentPackage pkg) {
        return pkg != null && pkg.isValidPackage();
    }

    public void submitDocuments(CustomsBroker broker, DocumentPackage pkg) {
        System.out.println("[Подача] Операція: пакет " + pkg.getPackageId()
                + " від імпортера " + getName() + " -> передано брокеру");
    }

    public String getTaxId() {
        return taxId;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }
}
