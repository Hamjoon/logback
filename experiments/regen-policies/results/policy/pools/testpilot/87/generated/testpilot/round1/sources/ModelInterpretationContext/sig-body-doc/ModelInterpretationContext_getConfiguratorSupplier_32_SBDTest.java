package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getConfiguratorSupplier_32_SBDTest {

    @Test
    public void testGetConfiguratorSupplier() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify that a newly created ModelInterpretationContext returns null
        //    when no configurator supplier has been set.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        assertNull("Configurator supplier should be null by default", mic.getConfiguratorSupplier());

        // --------------------------------------------------------------------
        // 2. Install a supplier via reflection (ModelInterpretationContext does not
        //    expose a public setter) and verify that the getter returns the same
        //    instance.
        // --------------------------------------------------------------------
        GenericXMLConfigurator mockConfigurator = Mockito.mock(GenericXMLConfigurator.class);
        Supplier<GenericXMLConfigurator> supplier = () -> mockConfigurator;

        // Access the private field 'configuratorSupplier' and set it.
        Field supplierField = ModelInterpretationContext.class.getDeclaredField("configuratorSupplier");
        supplierField.setAccessible(true);
        supplierField.set(mic, supplier);

        // Retrieve the supplier through the public getter.
        Supplier<? extends GenericXMLConfigurator> returnedSupplier = mic.getConfiguratorSupplier();

        // Assertions
        assertNotNull("Configurator supplier should not be null after being set", returnedSupplier);
        assertSame("Returned supplier must be the same instance that was set", supplier, returnedSupplier);
        assertSame("Supplier must produce the expected configurator instance",
                mockConfigurator, returnedSupplier.get());
    }
}
