import java.util.List;

public interface DeclarationItemStorage {
    void saveDeclarationItem(String declarationNumber, DeclarationItem item);

    List<StoredDeclarationItem> getAllSavedItems();

    void clearSavedItems();
}
