import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_setConfiguratorSupplier_Test {

    // mocked dependency for the constructor
    @Mock
    Context mockContext;

    // instance under test
//     ModelInterpretationContext mic;

//     class MyConfigurator extends GenericXMLConfigurator {
    }

//     class MyConfigurator extends GenericXMLConfigurator {
    }

    // No additional behaviour needed for this test
    @BeforeEach
    void setupBeforeEach() {
//         mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    void setConfiguratorSupplier_assignsSupplier() {
        @SuppressWarnings("unchecked")
        Supplier<GenericXMLConfigurator> supplier = mock(Supplier.class);
        GenericXMLConfigurator mockConfigurator = mock(GenericXMLConfigurator.class);
        when(supplier.get()).thenReturn(mockConfigurator);
        mic.setConfiguratorSupplier(supplier);
        assertSame(supplier, mic.getConfiguratorSupplier(), "The configurator supplier set should be the same instance returned by the getter");
    }

    @Test
    void setConfiguratorSupplier_allowsNull() {
        mic.setConfiguratorSupplier(null);
        assertNull(mic.getConfiguratorSupplier(), "Getter should return null after a null supplier has been set");
    }

    /**
     * A lambda (or method reference) that returns a subclass of {@link GenericXMLConfigurator}
     * should be accepted and returned unchanged by the getter.
     */
//     @Test
//     void setConfiguratorSupplier_acceptsLambdaReturningSubclass() {
//         class MyConfigurator extends GenericXMLConfigurator {
//         }
//         Supplier<GenericXMLConfigurator> lambdaSupplier = MyConfigurator::new;
//         mic.setConfiguratorSupplier(lambdaSupplier);
//         Supplier<? extends GenericXMLConfigurator> stored = mic.getConfiguratorSupplier();
//         assertNotNull(stored, "Stored supplier should not be null");
//         assertSame(lambdaSupplier, stored, "The lambda supplier should be stored unchanged");
//         GenericXMLConfigurator instance = stored.get();
//         assertTrue(instance instanceof MyConfigurator, "Supplier should produce an instance of the subclass");
//     }

    /**
     * Calling {@code setConfiguratorSupplier} twice should replace the previously stored supplier;
     * the getter must return the most recent supplier.
     */
    @Test
    void setConfiguratorSupplier_replacesPreviousSupplier() {
        @SuppressWarnings("unchecked")
        Supplier<GenericXMLConfigurator> firstSupplier = mock(Supplier.class);
        @SuppressWarnings("unchecked")
        Supplier<GenericXMLConfigurator> secondSupplier = mock(Supplier.class);
        mic.setConfiguratorSupplier(firstSupplier);
        mic.setConfiguratorSupplier(secondSupplier);
        assertSame(secondSupplier, mic.getConfiguratorSupplier(), "Getter should return the most recently set supplier");
    }
}