import com.google.inject.Inject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SqliteDeclarationItemStorage implements DeclarationItemStorage {
    private final Connection connection;

    @Inject
    public SqliteDeclarationItemStorage(Connection connection) {
        this.connection = connection;
        prepareTable();
    }

    public SqliteDeclarationItemStorage(Connection connection, boolean prepareTable) {
        this.connection = connection;
        if (prepareTable) {
            prepareTable();
        }
    }

    private void prepareTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS declaration_items (
                    declaration_number TEXT NOT NULL,
                    item_number INTEGER NOT NULL,
                    description TEXT NOT NULL,
                    commodity_code TEXT NOT NULL,
                    invoice_value REAL NOT NULL,
                    net_weight_kg REAL NOT NULL,
                    origin_country TEXT NOT NULL,
                    PRIMARY KEY (declaration_number, item_number)
                )
                """;
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException ex) {
            throw new IllegalStateException("Не вдалося підготувати таблицю declaration_items: "
                    + ex.getMessage(), ex);
        }
    }

    @Override
    public void saveDeclarationItem(String declarationNumber, DeclarationItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Товарна позиція не може бути порожньою.");
        }
        String sql = """
                INSERT INTO declaration_items
                (declaration_number, item_number, description, commodity_code,
                 invoice_value, net_weight_kg, origin_country)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(declaration_number, item_number) DO UPDATE SET
                    description = excluded.description,
                    commodity_code = excluded.commodity_code,
                    invoice_value = excluded.invoice_value,
                    net_weight_kg = excluded.net_weight_kg,
                    origin_country = excluded.origin_country
                """;
        boolean originalAutoCommit = true;
        try {
            originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, declarationNumber);
                statement.setInt(2, item.getItemNumber());
                statement.setString(3, item.getDescription());
                statement.setString(4, item.getCommodityCode());
                statement.setDouble(5, item.getInvoiceValue());
                statement.setDouble(6, item.getNetWeightKg());
                statement.setString(7, item.getOriginCountry());
                statement.executeUpdate();
            }
            connection.commit();
        } catch (SQLException ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                ex.addSuppressed(rollbackError);
            }
            throw new IllegalStateException("Не вдалося записати товарну позицію до SQLite: "
                    + ex.getMessage(), ex);
        } finally {
            try {
                connection.setAutoCommit(originalAutoCommit);
            } catch (SQLException ex) {
                throw new IllegalStateException("Не вдалося відновити режим транзакції SQLite: "
                        + ex.getMessage(), ex);
            }
        }
    }

    @Override
    public List<StoredDeclarationItem> getAllSavedItems() {
        String sql = """
                SELECT declaration_number, item_number, description, commodity_code,
                       invoice_value, net_weight_kg, origin_country
                FROM declaration_items
                ORDER BY declaration_number, item_number
                """;
        List<StoredDeclarationItem> items = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                items.add(new StoredDeclarationItem(
                        result.getString("declaration_number"),
                        result.getInt("item_number"),
                        result.getString("description"),
                        result.getString("commodity_code"),
                        result.getDouble("invoice_value"),
                        result.getDouble("net_weight_kg"),
                        result.getString("origin_country")));
            }
            return items;
        } catch (SQLException ex) {
            throw new IllegalStateException("Не вдалося прочитати товарні позиції зі SQLite: "
                    + ex.getMessage(), ex);
        }
    }

    @Override
    public void clearSavedItems() {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM declaration_items");
        } catch (SQLException ex) {
            throw new IllegalStateException("Не вдалося очистити попередні товарні позиції: "
                    + ex.getMessage(), ex);
        }
    }
}
