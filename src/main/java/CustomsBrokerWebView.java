import java.util.List;

public class CustomsBrokerWebView {
    public Response items(List<DeclarationItem> items) {
        return new Response(200, items);
    }

    public Response created() {
        return message(201, "Позицію додано.");
    }

    public Response updated() {
        return message(200, "Позицію оновлено.");
    }

    public Response deleted() {
        return message(200, "Позицію видалено.");
    }

    public Response badRequest(String message) {
        return message(400, message);
    }

    public Response notFound(String message) {
        return message(404, message);
    }

    public Response conflict(String message) {
        return message(409, message);
    }

    public Response internalError() {
        return message(500, "Внутрішня помилка сервера.");
    }

    private Response message(int status, String message) {
        return new Response(status, new Message(message));
    }

    public record Response(int status, Object body) {
    }

    public record Message(String message) {
    }
}
