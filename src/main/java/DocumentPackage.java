public class DocumentPackage {
    private String packageId;
    private String invoiceNumber;
    private String contractNumber;
    private boolean hasPackingList;
    private boolean hasCertificateOfOrigin;

    public DocumentPackage(String packageId, String invoiceNumber, String contractNumber) {
        this(packageId, invoiceNumber, contractNumber, false, false);
    }

    public DocumentPackage(String packageId, String invoiceNumber, String contractNumber,
                           boolean hasPackingList, boolean hasCertificateOfOrigin) {
        this.packageId = packageId;
        this.invoiceNumber = invoiceNumber;
        this.contractNumber = contractNumber;
        this.hasPackingList = hasPackingList;
        this.hasCertificateOfOrigin = hasCertificateOfOrigin;
    }

    public boolean isValidPackage() {
        return packageId != null && !packageId.trim().isEmpty()
                && invoiceNumber != null && !invoiceNumber.trim().isEmpty()
                && contractNumber != null && !contractNumber.trim().isEmpty()
                && hasPackingList;
    }

    public String getPackageId() {
        return packageId;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public boolean hasPackingList() {
        return hasPackingList;
    }

    public boolean hasCertificateOfOrigin() {
        return hasCertificateOfOrigin;
    }
}
