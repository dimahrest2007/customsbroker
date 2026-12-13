public class DeclarationItemRequest {
    private Integer itemNumber;
    private String description;
    private String commodityCode;
    private Double invoiceValue;
    private Double netWeightKg;
    private String originCountry;

    public DeclarationItemRequest() {
    }

    public DeclarationItem toDeclarationItem() {
        if (itemNumber == null || description == null || commodityCode == null
                || invoiceValue == null || netWeightKg == null || originCountry == null) {
            throw new IllegalArgumentException("Усі поля товарної позиції є обов'язковими.");
        }
        return new DeclarationItem(itemNumber, description, commodityCode,
                invoiceValue, netWeightKg, originCountry);
    }

    public Integer getItemNumber() {
        return itemNumber;
    }

    public void setItemNumber(Integer itemNumber) {
        this.itemNumber = itemNumber;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCommodityCode() {
        return commodityCode;
    }

    public void setCommodityCode(String commodityCode) {
        this.commodityCode = commodityCode;
    }

    public Double getInvoiceValue() {
        return invoiceValue;
    }

    public void setInvoiceValue(Double invoiceValue) {
        this.invoiceValue = invoiceValue;
    }

    public Double getNetWeightKg() {
        return netWeightKg;
    }

    public void setNetWeightKg(Double netWeightKg) {
        this.netWeightKg = netWeightKg;
    }

    public String getOriginCountry() {
        return originCountry;
    }

    public void setOriginCountry(String originCountry) {
        this.originCountry = originCountry;
    }
}
