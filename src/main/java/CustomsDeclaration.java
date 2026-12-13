import java.util.ArrayList;
import java.util.List;
import com.google.inject.Inject;
import com.google.inject.name.Named;

public class CustomsDeclaration {
    private String declarationNumber;
    private String importerId;
    private String brokerId;
    private String status;
    private List<DeclarationItem> items;
    private double totalCustomsValue;
    private double totalCalculatedDuty;
    private boolean dutyPaid;
    private boolean dutiesCalculated;
    private boolean inspectionPassed;
    private final DeclarationItemStorage storage;

    @Inject
    public CustomsDeclaration(@Named("declarationNumber") String declarationNumber,
                              @Named("importerId") String importerId,
                              @Named("brokerId") String brokerId,
                              DeclarationItemStorage storage) {
        this.declarationNumber = declarationNumber;
        this.importerId = importerId;
        this.brokerId = brokerId;
        this.status = "DocumentsReceived";
        this.items = new ArrayList<DeclarationItem>();
        this.storage = storage;
        for (StoredDeclarationItem stored : storage.getSavedItemsForDeclaration(declarationNumber)) {
            items.add(new DeclarationItem(stored.getItemNumber(), stored.getDescription(),
                    stored.getCommodityCode(), stored.getInvoiceValue(),
                    stored.getNetWeightKg(), stored.getOriginCountry()));
        }
        recalculateCustomsValue();
    }

    public synchronized void addItem(DeclarationItem item) {
        ensureItemsCanChange();
        if (item == null) {
            throw new IllegalArgumentException("Товарна позиція не може бути порожньою.");
        }
        if (findItemIndex(item.getItemNumber()) >= 0) {
            throw new IllegalArgumentException("Товарна позиція з таким номером уже існує.");
        }
        try {
            storage.saveDeclarationItem(declarationNumber, item);
        } catch (RuntimeException ex) {
            throw new StorageOperationException("Не вдалося зберегти товарну позицію декларації "
                    + declarationNumber + ": " + ex.getMessage(), ex);
        }
        items.add(item);
        recalculateCustomsValue();
    }

    public synchronized void updateItem(int itemNumber, DeclarationItem updatedItem) {
        ensureItemsCanChange();
        if (updatedItem == null || itemNumber != updatedItem.getItemNumber()) {
            throw new IllegalArgumentException("Номер товарної позиції під час виправлення змінювати не можна.");
        }
        int index = findItemIndex(itemNumber);
        if (index < 0) {
            throw new DeclarationItemNotFoundException("Товарну позицію не знайдено.");
        }
        try {
            if (!storage.updateDeclarationItem(declarationNumber, itemNumber, updatedItem)) {
                throw new DeclarationItemNotFoundException("Товарну позицію не знайдено.");
            }
        } catch (DeclarationItemNotFoundException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new StorageOperationException("Не вдалося оновити товарну позицію: "
                    + ex.getMessage(), ex);
        }
        items.set(index, updatedItem);
        recalculateCustomsValue();
    }

    public synchronized void deleteItem(int itemNumber) {
        ensureItemsCanChange();
        int index = findItemIndex(itemNumber);
        if (index < 0) {
            throw new DeclarationItemNotFoundException("Товарну позицію не знайдено.");
        }
        try {
            if (!storage.deleteDeclarationItem(declarationNumber, itemNumber)) {
                throw new DeclarationItemNotFoundException("Товарну позицію не знайдено.");
            }
        } catch (DeclarationItemNotFoundException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new StorageOperationException("Не вдалося видалити товарну позицію: "
                    + ex.getMessage(), ex);
        }
        items.remove(index);
        recalculateCustomsValue();
    }

    private void ensureItemsCanChange() {
        if (isTerminalStatus()) {
            throw new TerminalDeclarationModificationException(
                    "Зміну товарних позицій у кінцевому стані заборонено.");
        }
    }

    private int findItemIndex(int itemNumber) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getItemNumber() == itemNumber) {
                return i;
            }
        }
        return -1;
    }

    public synchronized List<DeclarationItem> getItems() {
        return new ArrayList<DeclarationItem>(items);
    }

    private void recalculateCustomsValue() {
        totalCustomsValue = 0.0;
        for (DeclarationItem item : items) {
            totalCustomsValue += item.getInvoiceValue();
        }
    }

    public double calculateDuties(double rate) {
        ensureValidItems();
        totalCalculatedDuty = round(totalCustomsValue * rate);
        dutiesCalculated = true;
        return totalCalculatedDuty;
    }

    public double calculateDuties(double rate, double preferentialDiscount) {
        ensureValidItems();
        double baseDuty = totalCustomsValue * rate;
        totalCalculatedDuty = round(baseDuty * (1.0 - preferentialDiscount));
        dutiesCalculated = true;
        return totalCalculatedDuty;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public boolean validateCommodityCodes(CommodityCodeRegistry registry) {
        if (items.isEmpty()) {
            return false;
        }
        for (DeclarationItem item : items) {
            if (!registry.validateCodeFormat(item.getCommodityCode())
                    || !registry.containsCode(item.getCommodityCode())) {
                return false;
            }
        }
        return true;
    }

    public boolean ensureValidItems() {
        if (items.isEmpty()) {
            throw new IllegalStateException("Декларація не містить товарних позицій.");
        }
        return true;
    }

    public void markDutiesPaid() {
        if (isTerminalStatus()) {
            throw new IllegalStateException("Сплату не можна змінювати у кінцевому стані.");
        }
        if (!dutiesCalculated) {
            throw new IllegalStateException("Сплату не можна підтвердити до розрахунку митних платежів.");
        }
        dutyPaid = true;
    }

    public void recordInspectionResult(boolean passed) {
        if (isTerminalStatus()) {
            throw new IllegalStateException("Результат контролю не можна змінювати у кінцевому стані.");
        }
        inspectionPassed = passed;
    }

    public boolean isInspectionPassed() {
        return inspectionPassed;
    }

    public boolean areDutiesCalculated() {
        return dutiesCalculated;
    }

    public void updateStatus(String newStatus) {
        if (isTerminalStatus()) {
            throw new IllegalStateException("Перехід зі стану " + status + " заборонений.");
        }

        boolean allowed = false;
        if ("DocumentsReceived".equals(status) && "DeclarationDrafting".equals(newStatus)) allowed = true;
        if ("DeclarationDrafting".equals(status) && "DeclarationVerified".equals(newStatus)) allowed = true;
        if ("DeclarationVerified".equals(status) && "InspectionAssigned".equals(newStatus)) allowed = true;
        if ("InspectionAssigned".equals(status) && "DutiesCalculatedAndPaid".equals(newStatus)
                && dutiesCalculated && inspectionPassed && dutyPaid) allowed = true;
        if ("DutiesCalculatedAndPaid".equals(status) && "CargoReleased".equals(newStatus)
                && dutiesCalculated && inspectionPassed && dutyPaid) allowed = true;
        if (!"CargoReleased".equals(status) && !"Rejected".equals(status)
                && "Rejected".equals(newStatus)) allowed = true;

        if (!allowed) {
            throw new IllegalStateException("Заборонений перехід стану: " + status + " -> " + newStatus);
        }
        status = newStatus;
    }

    public boolean isTerminalStatus() {
        return "Rejected".equals(status) || "CargoReleased".equals(status);
    }

    public String getStatus() {
        return status;
    }

    public double getTotalCustomsValue() {
        return totalCustomsValue;
    }

    public double getTotalCalculatedDuty() {
        return totalCalculatedDuty;
    }

    public boolean isDutyPaid() {
        return dutyPaid;
    }

    public String getDeclarationNumber() {
        return declarationNumber;
    }

    public String getImporterId() {
        return importerId;
    }

    public String getBrokerId() {
        return brokerId;
    }
}

final class DeclarationItemNotFoundException extends RuntimeException {
    DeclarationItemNotFoundException(String message) {
        super(message);
    }
}

final class TerminalDeclarationModificationException extends RuntimeException {
    TerminalDeclarationModificationException(String message) {
        super(message);
    }
}

final class StorageOperationException extends RuntimeException {
    StorageOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
