package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setConfiguratorSupplier_33_STest {

    @Test
    public void testSetConfiguratorSupplier() throws Exception {
        // Arrange: create a mock Context and the object under test
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create a Supplier that returns a mock GenericXMLConfigurator
        Supplier<GenericXMLConfigurator> supplier = () -> {
            GenericXMLConfigurator mockConfigurator = Mockito.mock(GenericXMLConfigurator.class);
            // optional: stub any method if needed – not required for this test
            return mockConfigurator;
        };

        // Act: set the supplier
        mic.setConfiguratorSupplier(supplier);

        // Assert 1: the internal field "configuratorSupplier" now holds the same instance
        Field field = ModelInterpretationContext.class.getDeclaredField("configuratorSupplier");
        field.setAccessible(true);
        Object fieldValue = field.get(mic);
        assertSame("The configuratorSupplier field should reference the supplied instance", supplier, fieldValue);

        // Assert 2: invoking the supplier through the context yields a non‑null GenericXMLConfigurator
        @SuppressWarnings("unchecked")
        Supplier<? extends GenericXMLConfigurator> storedSupplier = (Supplier<? extends GenericXMLConfigurator>) fieldValue;
        GenericXMLConfigurator configurator = storedSupplier.get();
        assertNotNull("Supplier should produce a non‑null GenericXMLConfigurator", configurator);
        assertTrue("Returned object should be an instance of GenericXMLConfigurator",
                configurator instanceof GenericXMLConfigurator);
    }
}
