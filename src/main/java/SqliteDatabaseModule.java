import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class SqliteDatabaseModule extends AbstractModule {
    public static final String DATABASE_URL = "jdbc:sqlite:target/customsbroker.db";

    @Override
    protected void configure() {
        bind(DeclarationItemStorage.class).to(SqliteDeclarationItemStorage.class).in(Singleton.class);
        bind(CustomsBrokerWebServer.class).to(JavalinCustomsBrokerWebServer.class);
    }

    @Provides
    @Singleton
    Connection provideConnection() {
        java.io.File target = new java.io.File("target");
        if (!target.exists() && !target.mkdirs()) {
            throw new IllegalStateException("Не вдалося створити каталог target для SQLite-бази.");
        }
        try {
            return DriverManager.getConnection(DATABASE_URL);
        } catch (SQLException ex) {
            throw new IllegalStateException("Не вдалося під'єднатися до SQLite-бази: " + ex.getMessage(), ex);
        }
    }
}
