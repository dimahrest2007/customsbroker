public class StoredDeclarationItem {
    private final String declarationNumber;
    private final int itemNumber;
    private final String description;
    private final String commodityCode;
    private final double invoiceValue;
    private final double netWeightKg;
    private final String originCountry;

    public StoredDeclarationItem(String declarationNumber, int itemNumber,
                                 String description, String commodityCode,
                                 double invoiceValue, double netWeightKg,
                                 String originCountry) {
        this.declarationNumber = declarationNumber;
        this.itemNumber = itemNumber;
        this.description = description;
        this.commodityCode = commodityCode;
        this.invoiceValue = invoiceValue;
        this.netWeightKg = netWeightKg;
        this.originCountry = originCountry;
    }

    public String getDeclarationNumber() {
        return declarationNumber;
    }

    public int getItemNumber() {
        return itemNumber;
    }

    public String getDescription() {
        return description;
    }

    public String getCommodityCode() {
        return commodityCode;
    }

    public double getInvoiceValue() {
        return invoiceValue;
    }

    public double getNetWeightKg() {
        return netWeightKg;
    }

    public String getOriginCountry() {
        return originCountry;
    }
}
