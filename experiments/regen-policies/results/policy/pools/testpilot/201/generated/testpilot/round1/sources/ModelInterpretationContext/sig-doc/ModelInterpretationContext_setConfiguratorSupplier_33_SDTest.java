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
        // Arrange: create a mock Context and ModelInterpretationContext instance
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create a mock GenericXMLConfigurator and a Supplier that returns it
        GenericXMLConfigurator mockConfigurator = Mockito.mock(GenericXMLConfigurator.class);
        Supplier<? extends GenericXMLConfigurator> supplier = () -> mockConfigurator;

        // Act: set the configurator supplier
        mic.setConfiguratorSupplier(supplier);

        // Assert: the private field 'configuratorSupplier' now holds the supplied instance
        Field field = ModelInterpretationContext.class.getDeclaredField("configuratorSupplier");
        field.setAccessible(true);
        Object fieldValue = field.get(mic);
        assertSame("Configurator supplier should be stored unchanged", supplier, fieldValue);
    }
}
