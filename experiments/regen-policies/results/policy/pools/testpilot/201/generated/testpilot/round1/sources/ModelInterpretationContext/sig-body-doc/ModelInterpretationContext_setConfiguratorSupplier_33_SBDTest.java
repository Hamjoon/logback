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
public class ModelInterpretationContext_setConfiguratorSupplier_33_SBDTest {

    @Test
    public void testSetConfiguratorSupplier() throws Exception {
        // Arrange: create the context and a mock supplier that returns a mock configurator
        ModelInterpretationContext mic = new ModelInterpretationContext();

        @SuppressWarnings("unchecked")
        Supplier<GenericXMLConfigurator> mockSupplier = (Supplier<GenericXMLConfigurator>) Mockito.mock(Supplier.class);
        GenericXMLConfigurator mockConfigurator = Mockito.mock(GenericXMLConfigurator.class);
        Mockito.when(mockSupplier.get()).thenReturn(mockConfigurator);

        // Act: set the supplier on the context
        mic.setConfiguratorSupplier(mockSupplier);

        // Assert: the private field 'configuratorSupplier' now holds the supplied mock
        Field supplierField = ModelInterpretationContext.class.getDeclaredField("configuratorSupplier");
        supplierField.setAccessible(true);
        Object fieldValue = supplierField.get(mic);

        assertSame("The configuratorSupplier field should contain the supplier passed to setConfiguratorSupplier",
                mockSupplier, fieldValue);
    }
}
