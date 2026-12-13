import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.Javalin;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JavalinCustomsBrokerWebServer implements CustomsBrokerWebServer, AutoCloseable {
    private static final Logger LOGGER = LoggerFactory.getLogger(JavalinCustomsBrokerWebServer.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private Javalin app;

    @Override
    public void start(CustomsBrokerController controller, int port) {
        app = Javalin.create(config -> config.staticFiles.add("/public"));
        app.get("/api/customsbroker", ctx -> write(ctx, controller.getItems()));
        app.post("/api/customsbroker", ctx -> {
            DeclarationItemRequest request = readRequest(ctx);
            write(ctx, request == null
                    ? controller.badRequest("Некоректний формат JSON.")
                    : controller.addItem(request));
        });
        app.put("/api/customsbroker/{id}", ctx -> {
            Integer itemNumber = readItemNumber(ctx);
            DeclarationItemRequest request = readRequest(ctx);
            if (itemNumber == null) {
                write(ctx, controller.badRequest("Номер позиції має бути додатним цілим числом."));
            } else if (request == null) {
                write(ctx, controller.badRequest("Некоректний формат JSON."));
            } else {
                write(ctx, controller.updateItem(itemNumber, request));
            }
        });
        app.delete("/api/customsbroker/{id}", ctx -> {
            Integer itemNumber = readItemNumber(ctx);
            write(ctx, itemNumber == null
                    ? controller.badRequest("Номер позиції має бути додатним цілим числом.")
                    : controller.deleteItem(itemNumber));
        });
        app.start(port);
    }

    private DeclarationItemRequest readRequest(Context ctx) {
        try {
            return objectMapper.readValue(ctx.body(), DeclarationItemRequest.class);
        } catch (JsonProcessingException ex) {
            return null;
        }
    }

    private Integer readItemNumber(Context ctx) {
        try {
            int itemNumber = Integer.parseInt(ctx.pathParam("id"));
            return itemNumber > 0 ? itemNumber : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void write(Context ctx, CustomsBrokerWebView.Response response) {
        try {
            ctx.status(response.status())
                    .contentType("application/json; charset=utf-8")
                    .result(objectMapper.writeValueAsString(response.body()));
        } catch (JsonProcessingException ex) {
            LOGGER.error("Не вдалося сформувати JSON-відповідь.", ex);
            ctx.status(500).contentType("application/json; charset=utf-8")
                    .result("{\"message\":\"Внутрішня помилка сервера.\"}");
        }
    }

    @Override
    public void close() {
        if (app != null) {
            app.stop();
        }
    }
}
