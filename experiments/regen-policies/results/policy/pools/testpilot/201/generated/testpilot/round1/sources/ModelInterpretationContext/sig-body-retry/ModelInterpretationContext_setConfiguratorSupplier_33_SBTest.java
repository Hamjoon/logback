package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ModelInterpretationContext#setConfiguratorSupplier(java.util.function.Supplier)}.
 */
public class ModelInterpretationContext_setConfiguratorSupplier_33_SBTest {

    @Test
    public void testSetConfiguratorSupplier() throws Exception {
        // Arrange: create a mock Context required by the ModelInterpretationContext constructor
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create a supplier that returns a mock configurator
        GenericXMLConfigurator mockConfigurator = Mockito.mock(GenericXMLConfigurator.class);
        Supplier<? extends GenericXMLConfigurator> supplier = () -> mockConfigurator;

        // Act: set the supplier
        mic.setConfiguratorSupplier(supplier);

        // Assert: the private field "configuratorSupplier" now holds the same supplier instance
        Field field = ModelInterpretationContext.class.getDeclaredField("configuratorSupplier");
        field.setAccessible(true);
        Object storedSupplier = field.get(mic);
        assertSame("The configurator supplier should be stored unchanged", supplier, storedSupplier);
    }
}
