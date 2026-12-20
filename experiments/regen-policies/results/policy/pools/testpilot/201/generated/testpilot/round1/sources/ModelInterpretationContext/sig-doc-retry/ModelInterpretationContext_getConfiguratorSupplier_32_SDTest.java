package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import java.util.function.Supplier;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getConfiguratorSupplier()}.
 */
public class ModelInterpretationContext_getConfiguratorSupplier_32_SDTest {

    @Test
    public void testGetConfiguratorSupplier() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a ModelInterpretationContext with minimal (mocked) deps
        // --------------------------------------------------------------------
        Model mockModel = Mockito.mock(Model.class);
        Context mockContext = Mockito.mock(Context.class);
        PropertyContainer mockPropertyContainer = Mockito.mock(PropertyContainer.class);

        // The only public constructor currently available takes a Context.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Inject the remaining dependencies via reflection (they are private fields).
        Field modelField = ModelInterpretationContext.class.getDeclaredField("model");
        modelField.setAccessible(true);
        modelField.set(mic, mockModel);

        Field propertyContainerField = ModelInterpretationContext.class.getDeclaredField("propertyContainer");
        propertyContainerField.setAccessible(true);
        propertyContainerField.set(mic, mockPropertyContainer);

        // --------------------------------------------------------------------
        // Act & Assert – default supplier should be null
        // --------------------------------------------------------------------
        Supplier<? extends GenericXMLConfigurator> defaultSupplier = mic.getConfiguratorSupplier();
        assertThat("Default configurator supplier must be null", defaultSupplier, is(nullValue()));

        // --------------------------------------------------------------------
        // Arrange – create a supplier that returns a mock configurator
        // --------------------------------------------------------------------
        GenericXMLConfigurator mockConfigurator = Mockito.mock(GenericXMLConfigurator.class);
        Supplier<GenericXMLConfigurator> testSupplier = () -> mockConfigurator;

        // --------------------------------------------------------------------
        // Use reflection to inject the supplier (no public setter exists)
        // --------------------------------------------------------------------
        Field supplierField = ModelInterpretationContext.class.getDeclaredField("configuratorSupplier");
        supplierField.setAccessible(true);
        supplierField.set(mic, testSupplier);

        // --------------------------------------------------------------------
        // Act – retrieve the supplier again
        // --------------------------------------------------------------------
        Supplier<? extends GenericXMLConfigurator> retrievedSupplier = mic.getConfiguratorSupplier();

        // --------------------------------------------------------------------
        // Assert – the retrieved supplier is the same instance we injected
        // --------------------------------------------------------------------
        assertThat("Configurator supplier should be the one we set", retrievedSupplier, sameInstance(testSupplier));
        // Additionally verify that invoking the supplier yields the mock configurator
        assertThat("Supplier should return the mock configurator", retrievedSupplier.get(), sameInstance(mockConfigurator));
    }
}
