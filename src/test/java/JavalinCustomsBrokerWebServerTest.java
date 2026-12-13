import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.DriverManager;

import static org.junit.jupiter.api.Assertions.*;

class JavalinCustomsBrokerWebServerTest {
    private Connection connection;
    private CustomsDeclaration declaration;
    private JavalinCustomsBrokerWebServer server;
    private HttpClient client;
    private int port;

    @BeforeEach
    void setUp() throws Exception {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        SqliteDeclarationItemStorage storage = new SqliteDeclarationItemStorage(connection);
        declaration = new CustomsDeclaration("UA-DECL-2026-001", "IMP-001", "BRK-001", storage);
        server = new JavalinCustomsBrokerWebServer();
        client = HttpClient.newHttpClient();
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        server.start(new CustomsBrokerController(declaration, new CustomsBrokerWebView()), port);
    }

    @AfterEach
    void tearDown() throws Exception {
        server.close();
        connection.close();
    }

    @Test
    void servesPageAndListsEmptyAndSavedItems() throws Exception {
        HttpResponse<String> page = send("GET", "/", null);
        assertEquals(200, page.statusCode());
        assertTrue(page.body().contains("Товарні позиції декларації"));

        HttpResponse<String> empty = send("GET", "/api/customsbroker", null);
        assertEquals(200, empty.statusCode());
        assertEquals("[]", empty.body());

        assertEquals(201, send("POST", "/api/customsbroker", validItem(1, "Ноутбук")).statusCode());
        HttpResponse<String> populated = send("GET", "/api/customsbroker", null);
        assertEquals(200, populated.statusCode());
        assertTrue(populated.body().contains("\"itemNumber\":1"));
        assertTrue(populated.body().contains("Ноутбук"));
        JsonNode item = new ObjectMapper().readTree(populated.body()).get(0);
        assertEquals(6, item.size());
        assertTrue(item.has("itemNumber"));
        assertTrue(item.has("description"));
        assertTrue(item.has("commodityCode"));
        assertTrue(item.has("invoiceValue"));
        assertTrue(item.has("netWeightKg"));
        assertTrue(item.has("originCountry"));
        assertFalse(item.has("itemDetails"));
    }

    @Test
    void validatesCreatesUpdatesAndDeletesThroughHttp() throws Exception {
        assertEquals(400, send("POST", "/api/customsbroker", validItem(0, "Помилка")).statusCode());
        assertEquals(400, send("POST", "/api/customsbroker", "{\"itemNumber\":1}").statusCode());
        assertEquals(400, send("DELETE", "/api/customsbroker/0", null).statusCode());

        assertEquals(201, send("POST", "/api/customsbroker", validItem(1, "Перший")).statusCode());
        assertEquals(400, send("POST", "/api/customsbroker", validItem(1, "Дубль")).statusCode());
        assertEquals(200, send("PUT", "/api/customsbroker/1", validItem(1, "Оновлений")).statusCode());
        assertTrue(send("GET", "/api/customsbroker", null).body().contains("Оновлений"));
        assertEquals(400, send("PUT", "/api/customsbroker/1", validItem(2, "Інший номер")).statusCode());
        assertEquals(404, send("PUT", "/api/customsbroker/99", validItem(99, "Відсутній")).statusCode());
        assertEquals(404, send("DELETE", "/api/customsbroker/99", null).statusCode());
        assertEquals(200, send("DELETE", "/api/customsbroker/1", null).statusCode());
        assertEquals("[]", send("GET", "/api/customsbroker", null).body());
        assertEquals(404, send("DELETE", "/api/customsbroker/1", null).statusCode());
    }

    @Test
    void rejectsChangesInTerminalStateWithoutChangingStoredItems() throws Exception {
        send("POST", "/api/customsbroker", validItem(1, "Збережений"));
        declaration.updateStatus("Rejected");

        assertEquals(409, send("POST", "/api/customsbroker", validItem(2, "Новий")).statusCode());
        assertEquals(409, send("PUT", "/api/customsbroker/1", validItem(1, "Змінений")).statusCode());
        assertEquals(409, send("DELETE", "/api/customsbroker/1", null).statusCode());
        assertTrue(send("GET", "/api/customsbroker", null).body().contains("Збережений"));
    }

    private HttpResponse<String> send(String method, String path, String body)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path));
        if (body != null) {
            request.header("Content-Type", "application/json");
        }
        request.method(method, body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body));
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String validItem(int number, String description) {
        return "{\"itemNumber\":" + number
                + ",\"description\":\"" + description
                + "\",\"commodityCode\":\"8471.30.00\""
                + ",\"invoiceValue\":20000.0,\"netWeightKg\":3.5,\"originCountry\":\"DE\"}";
    }
}
