package ch.qos.logback.core.model.processor;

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
        // Arrange: create the context and a supplier that returns a mock configurator
        ModelInterpretationContext mic = new ModelInterpretationContext();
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
