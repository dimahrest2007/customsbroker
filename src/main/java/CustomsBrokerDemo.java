import com.google.inject.Guice;
import com.google.inject.Injector;

public class CustomsBrokerDemo {
    public static void main(String[] args) {
        Injector injector = Guice.createInjector(new SqliteDatabaseModule());
        DeclarationFactory declarationFactory = new DeclarationFactory(injector);
        CustomsDeclaration declaration = declarationFactory.createDeclaration(
                "UA-DECL-2026-001", "IMP-001", "BRK-001");
        CustomsBrokerWebView view = new CustomsBrokerWebView();
        CustomsBrokerController controller = new CustomsBrokerController(declaration, view);
        CustomsBrokerWebServer webServer = injector.getInstance(CustomsBrokerWebServer.class);
        webServer.start(controller, 8080);
    }
}
