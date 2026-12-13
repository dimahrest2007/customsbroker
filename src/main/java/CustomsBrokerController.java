import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CustomsBrokerController {
    private static final Logger LOGGER = LoggerFactory.getLogger(CustomsBrokerController.class);
    private final CustomsDeclaration declaration;
    private final CustomsBrokerWebView view;

    public CustomsBrokerController(CustomsDeclaration declaration, CustomsBrokerWebView view) {
        this.declaration = declaration;
        this.view = view;
    }

    public CustomsBrokerWebView.Response getItems() {
        return execute(() -> view.items(declaration.getItems()));
    }

    public CustomsBrokerWebView.Response addItem(DeclarationItemRequest request) {
        return execute(() -> {
            declaration.addItem(request.toDeclarationItem());
            return view.created();
        });
    }

    public CustomsBrokerWebView.Response updateItem(int itemNumber, DeclarationItemRequest request) {
        return execute(() -> {
            DeclarationItem item = request.toDeclarationItem();
            declaration.updateItem(itemNumber, item);
            return view.updated();
        });
    }

    public CustomsBrokerWebView.Response deleteItem(int itemNumber) {
        return execute(() -> {
            declaration.deleteItem(itemNumber);
            return view.deleted();
        });
    }

    public CustomsBrokerWebView.Response badRequest(String message) {
        return view.badRequest(message);
    }

    private CustomsBrokerWebView.Response execute(
            Supplier<CustomsBrokerWebView.Response> operation) {
        try {
            return operation.get();
        } catch (IllegalArgumentException ex) {
            return view.badRequest(ex.getMessage());
        } catch (DeclarationItemNotFoundException ex) {
            return view.notFound(ex.getMessage());
        } catch (TerminalDeclarationModificationException ex) {
            return view.conflict(ex.getMessage());
        } catch (StorageOperationException ex) {
            LOGGER.error("Не вдалося зберегти зміни товарної позиції.", ex);
            return view.internalError();
        }
    }
}
