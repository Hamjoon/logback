package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setConfiguratorSupplier_33_SBDTest {

    @Test
    public void testSetConfiguratorSupplier() throws Exception {
        // Arrange: create a mock Context required by the ModelInterpretationContext constructor
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create a Supplier that returns a mock GenericXMLConfigurator
        GenericXMLConfigurator mockConfigurator = Mockito.mock(GenericXMLConfigurator.class);
        Supplier<GenericXMLConfigurator> supplier = () -> mockConfigurator;

        // Act: set the supplier on the ModelInterpretationContext instance
        mic.setConfiguratorSupplier(supplier);

        // Assert: the private field 'configuratorSupplier' now holds the same supplier instance
        Field field = ModelInterpretationContext.class.getDeclaredField("configuratorSupplier");
        field.setAccessible(true);
        Object fieldValue = field.get(mic);
        assertSame("The configuratorSupplier field should reference the supplier passed to setConfiguratorSupplier",
                supplier, fieldValue);
    }
}
