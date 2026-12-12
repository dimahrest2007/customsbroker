import com.google.inject.Inject;
import com.google.inject.Injector;

public class DeclarationFactory {
    private final Injector parentInjector;

    @Inject
    public DeclarationFactory(Injector parentInjector) {
        this.parentInjector = parentInjector;
    }

    public CustomsDeclaration createDeclaration(String declarationNumber,
                                                String importerId, String brokerId) {
        Injector childInjector = parentInjector.createChildInjector(
                new DeclarationInjectorModule(declarationNumber, importerId, brokerId));
        return childInjector.getInstance(CustomsDeclaration.class);
    }
}
