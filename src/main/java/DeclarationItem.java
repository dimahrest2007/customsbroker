import com.fasterxml.jackson.annotation.JsonIgnore;

public class DeclarationItem {
    private int itemNumber;
    private String description;
    private String commodityCode;
    private double invoiceValue;
    private double netWeightKg;
    private String originCountry;

    public DeclarationItem(int itemNumber, String description, String commodityCode,
                           double invoiceValue, double netWeightKg, String originCountry) {
        if (itemNumber <= 0) {
            throw new IllegalArgumentException("Номер товарної позиції має бути додатним.");
        }
        if (description == null) {
            throw new IllegalArgumentException("Опис товарної позиції є обов'язковим.");
        }
        if (commodityCode == null || commodityCode.isBlank()) {
            throw new IllegalArgumentException("Код товару є обов'язковим.");
        }
        if (!Double.isFinite(invoiceValue) || invoiceValue <= 0) {
            throw new IllegalArgumentException("Митна вартість товарної позиції має бути додатною.");
        }
        if (!Double.isFinite(netWeightKg) || netWeightKg <= 0) {
            throw new IllegalArgumentException("Вага товарної позиції має бути додатною.");
        }
        if (originCountry == null || originCountry.isBlank()) {
            throw new IllegalArgumentException("Країна походження є обов'язковою.");
        }
        this.itemNumber = itemNumber;
        this.description = description;
        this.commodityCode = commodityCode;
        this.invoiceValue = invoiceValue;
        this.netWeightKg = netWeightKg;
        this.originCountry = originCountry;
    }

    @JsonIgnore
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
