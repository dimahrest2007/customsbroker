import java.util.List;

public interface DeclarationItemStorage {
    void saveDeclarationItem(String declarationNumber, DeclarationItem item);

    List<StoredDeclarationItem> getSavedItemsForDeclaration(String declarationNumber);

    List<StoredDeclarationItem> getAllSavedItems();

    boolean updateDeclarationItem(String declarationNumber, int itemNumber, DeclarationItem item);

    boolean deleteDeclarationItem(String declarationNumber, int itemNumber);

    void clearSavedItems();
}
