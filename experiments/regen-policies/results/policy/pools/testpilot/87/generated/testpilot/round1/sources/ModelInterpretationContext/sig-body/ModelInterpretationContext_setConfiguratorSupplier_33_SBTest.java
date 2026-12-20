package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setConfiguratorSupplier_33_SBTest {

    @Test
    public void testSetConfiguratorSupplier() throws Exception {
        // Arrange – create a mock Context and the object under test
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create a mock configurator and a supplier that returns it
        GenericXMLConfigurator mockConfigurator = Mockito.mock(GenericXMLConfigurator.class);
        Supplier<? extends GenericXMLConfigurator> supplier = () -> mockConfigurator;

        // Act – set the supplier
        mic.setConfiguratorSupplier(supplier);

        // Assert – the private field `configuratorSupplier` must now hold the supplied instance
        Field field = ModelInterpretationContext.class.getDeclaredField("configuratorSupplier");
        field.setAccessible(true);
        Object fieldValue = field.get(mic);
        assertNotNull("configuratorSupplier field should not be null after setting", fieldValue);
        assertTrue("configuratorSupplier field should be a Supplier", fieldValue instanceof Supplier);
        @SuppressWarnings("unchecked")
        Supplier<? extends GenericXMLConfigurator> storedSupplier = (Supplier<? extends GenericXMLConfigurator>) fieldValue;
        assertSame("The stored supplier must be the same instance that was set", supplier, storedSupplier);

        // Additionally verify that invoking the stored supplier yields the mock configurator
        GenericXMLConfigurator suppliedConfigurator = storedSupplier.get();
        assertSame("Supplier must return the mock configurator", mockConfigurator, suppliedConfigurator);
    }
}
