import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SqliteDeclarationItemStorageTest {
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
    void createsCompositePrimaryKey() throws SQLException {
        storage.saveDeclarationItem("MD-1", item(1, "Опис"));
        storage.saveDeclarationItem("MD-1", item(2, "Інша"));
        storage.saveDeclarationItem("MD-2", item(1, "Інша декларація"));

        storage.saveDeclarationItem("MD-1", item(1, "Оновлений"));

        assertEquals(1,
                storage.getAllSavedItems().stream()
                        .filter(item -> item.getDeclarationNumber().equals("MD-1")
                                && item.getItemNumber() == 1)
                        .count());
    }

    @Test
    void roundTripsAllAttributesAndEmptyText() {
        storage.saveDeclarationItem("MD-1",
                new DeclarationItem(7, "", "8471.30.00", 12.5, 3.25, "DE"));

        List<StoredDeclarationItem> items = storage.getAllSavedItems();
        assertEquals(1, items.size());
        StoredDeclarationItem item = items.get(0);
        assertEquals("MD-1", item.getDeclarationNumber());
        assertEquals(7, item.getItemNumber());
        assertEquals("", item.getDescription());
        assertEquals("8471.30.00", item.getCommodityCode());
        assertEquals(12.5, item.getInvoiceValue());
        assertEquals(3.25, item.getNetWeightKg());
        assertEquals("DE", item.getOriginCountry());
    }

    @Test
    void clearsPreviousItems() {
        storage.saveDeclarationItem("MD-1", item(1, "Перша"));
        storage.clearSavedItems();

        assertTrue(storage.getAllSavedItems().isEmpty());
    }

    @Test
    void updatesAndDeletesItemsWithinTheirDeclaration() {
        storage.saveDeclarationItem("MD-1", item(1, "Початковий"));
        storage.saveDeclarationItem("MD-2", item(1, "Інша декларація"));

        assertTrue(storage.updateDeclarationItem("MD-1", 1, item(1, "Оновлений")));
        assertFalse(storage.updateDeclarationItem("MD-1", 2, item(2, "Відсутній")));
        assertTrue(storage.deleteDeclarationItem("MD-1", 1));
        assertFalse(storage.deleteDeclarationItem("MD-1", 1));

        List<StoredDeclarationItem> remaining = storage.getSavedItemsForDeclaration("MD-2");
        assertEquals(1, remaining.size());
        assertEquals("Інша декларація", remaining.get(0).getDescription());
    }

    private DeclarationItem item(int number, String description) {
        return new DeclarationItem(number, description, "8471.30.00",
                100.0, 1.0, "UA");
    }
}
