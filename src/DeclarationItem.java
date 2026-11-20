public class DeclarationItem {
    private int itemNumber;
    private String description;
    private String commodityCode;
    private double invoiceValue;
    private double netWeightKg;
    private String originCountry;

    public DeclarationItem(int itemNumber, String description, String commodityCode,
                           double invoiceValue, double netWeightKg, String originCountry) {
        if (invoiceValue <= 0) {
            throw new IllegalArgumentException("Митна вартість товарної позиції має бути додатною.");
        }
        if (netWeightKg <= 0) {
            throw new IllegalArgumentException("Вага товарної позиції має бути додатною.");
        }
        this.itemNumber = itemNumber;
        this.description = description;
        this.commodityCode = commodityCode;
        this.invoiceValue = invoiceValue;
        this.netWeightKg = netWeightKg;
        this.originCountry = originCountry;
    }

    public String getItemDetails() {
        return "Позиція " + itemNumber + ": " + description + ", код " + commodityCode
                + ", вартість " + invoiceValue + ", вага " + netWeightKg + " кг";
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
