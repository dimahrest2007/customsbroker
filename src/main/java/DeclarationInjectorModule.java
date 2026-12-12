import com.google.inject.AbstractModule;
import com.google.inject.name.Names;

public class DeclarationInjectorModule extends AbstractModule {
    private final String declarationNumber;
    private final String importerId;
    private final String brokerId;

    public DeclarationInjectorModule(String declarationNumber, String importerId, String brokerId) {
        this.declarationNumber = declarationNumber;
        this.importerId = importerId;
        this.brokerId = brokerId;
    }

    @Override
    protected void configure() {
        bind(String.class).annotatedWith(Names.named("declarationNumber")).toInstance(declarationNumber);
        bind(String.class).annotatedWith(Names.named("importerId")).toInstance(importerId);
        bind(String.class).annotatedWith(Names.named("brokerId")).toInstance(brokerId);
    }
}
