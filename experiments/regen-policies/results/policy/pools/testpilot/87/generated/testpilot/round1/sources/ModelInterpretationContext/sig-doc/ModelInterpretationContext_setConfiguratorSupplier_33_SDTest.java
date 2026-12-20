package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setConfiguratorSupplier_33_SDTest {

    @Test
    public void testSetConfiguratorSupplier() throws Exception {
        // Arrange: mock the required Context and create a ModelInterpretationContext instance
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create a mock GenericXMLConfigurator and a Supplier that returns it
        GenericXMLConfigurator mockConfigurator = Mockito.mock(GenericXMLConfigurator.class);
        Supplier<GenericXMLConfigurator> supplier = () -> mockConfigurator;

        // Act: set the supplier
        mic.setConfiguratorSupplier(supplier);

        // Assert: the private field 'configuratorSupplier' should now reference the supplied instance
        Field field = ModelInterpretationContext.class.getDeclaredField("configuratorSupplier");
        field.setAccessible(true);
        Object fieldValue = field.get(mic);
        assertSame("Configurator supplier should be the one that was set", supplier, fieldValue);

        // Additionally, verify that the supplier indeed returns the mock configurator
        @SuppressWarnings("unchecked")
        Supplier<? extends GenericXMLConfigurator> storedSupplier = (Supplier<? extends GenericXMLConfigurator>) fieldValue;
        assertSame("Supplier should return the mock configurator", mockConfigurator, storedSupplier.get());
    }
}
