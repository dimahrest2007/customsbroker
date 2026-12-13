import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class CustomsDeclarationTest {
    private Connection connection;
    private SqliteDeclarationItemStorage storage;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        storage = new SqliteDeclarationItemStorage(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        connection.close();
    }

    @Test
    void loadsSavedItemsForItsDeclaration() {
        storage.saveDeclarationItem("UA-DECL-2026-001", item(1, "Збережений товар"));
        storage.saveDeclarationItem("UA-DECL-OTHER", item(2, "Інша декларація"));

        CustomsDeclaration declaration = declaration("UA-DECL-2026-001");

        assertEquals(1, declaration.getItems().size());
        assertEquals("Збережений товар", declaration.getItems().get(0).getDescription());
    }

    @Test
    void rejectsDuplicateItemsAndInvalidItemValuesWithoutChangingState() {
        CustomsDeclaration declaration = declaration("MD-1");
        declaration.addItem(item(1, "Перший товар"));

        assertThrows(IllegalArgumentException.class, () -> declaration.addItem(item(1, "Дубль")));
        assertThrows(IllegalArgumentException.class,
                () -> new DeclarationItem(0, "Опис", "8471.30.00", 10, 1, "UA"));
        assertThrows(IllegalArgumentException.class,
                () -> new DeclarationItem(2, "Опис", " ", 10, 1, "UA"));
        assertThrows(IllegalArgumentException.class,
                () -> new DeclarationItem(2, "Опис", "8471.30.00", Double.NaN, 1, "UA"));
        assertThrows(IllegalArgumentException.class,
                () -> new DeclarationItem(2, null, "8471.30.00", 10, 1, "UA"));
        assertThrows(IllegalArgumentException.class,
                () -> new DeclarationItem(2, "Опис", "8471.30.00", 10, 1, ""));

        assertEquals(1, declaration.getItems().size());
        assertEquals(1, storage.getSavedItemsForDeclaration("MD-1").size());
    }

    @Test
    void updateAndDeleteKeepModelAndStorageInSync() {
        CustomsDeclaration declaration = declaration("MD-2");
        declaration.addItem(item(1, "Початковий"));

        declaration.updateItem(1, item(1, "Оновлений"));
        assertEquals("Оновлений", declaration.getItems().get(0).getDescription());
        assertThrows(IllegalArgumentException.class, () -> declaration.updateItem(1, item(2, "Інший номер")));
        assertThrows(DeclarationItemNotFoundException.class, () -> declaration.deleteItem(9));

        declaration.deleteItem(1);
        assertTrue(declaration.getItems().isEmpty());
        assertTrue(storage.getSavedItemsForDeclaration("MD-2").isEmpty());
    }

    private CustomsDeclaration declaration(String number) {
        return new CustomsDeclaration(number, "IMP-001", "BRK-001", storage);
    }

    private DeclarationItem item(int number, String description) {
        return new DeclarationItem(number, description, "8471.30.00", 100, 1, "UA");
    }
}
