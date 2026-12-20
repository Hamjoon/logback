package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ModelInterpretationContext#setConfiguratorSupplier(java.util.function.Supplier)}.
 */
public class ModelInterpretationContext_setConfiguratorSupplier_33_STest {

    @Test
    public void testSetConfiguratorSupplier() throws Exception {
        // Arrange: create a mock Context required by the ModelInterpretationContext constructor
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create a mock configurator wrapped in a supplier
        GenericXMLConfigurator mockConfigurator = Mockito.mock(GenericXMLConfigurator.class);
        Supplier<GenericXMLConfigurator> supplier = () -> mockConfigurator;

        // Act: set the supplier on the context
        mic.setConfiguratorSupplier(supplier);

        // Assert: the private field "configuratorSupplier" now holds the same supplier instance
        java.lang.reflect.Field field = ModelInterpretationContext.class
                .getDeclaredField("configuratorSupplier");
        field.setAccessible(true);
        Object actualSupplier = field.get(mic);
        assertSame("Configurator supplier should be stored unchanged", supplier, actualSupplier);
    }
}
