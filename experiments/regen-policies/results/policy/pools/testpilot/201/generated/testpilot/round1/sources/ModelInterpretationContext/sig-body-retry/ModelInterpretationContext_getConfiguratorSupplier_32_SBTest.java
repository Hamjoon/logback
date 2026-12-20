package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.Resource;
import org.junit.Test;

import java.util.function.Supplier;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getConfiguratorSupplier_32_SBTest {

    @Test
    public void testGetConfiguratorSupplier() throws Exception {
        // Arrange: create a ModelInterpretationContext instance (using reflection to bypass any complex ctor)
        ModelInterpretationContext mic = ModelInterpretationContext.class
                .getDeclaredConstructor()
                .newInstance();

        // Create a supplier that returns a concrete (anonymous) GenericXMLConfigurator implementation
        Supplier<GenericXMLConfigurator> expectedSupplier = () -> new GenericXMLConfigurator() {
            @Override
            public void configureByResource(Resource resource) throws JoranException {
                // No‑op implementation for testing purposes
            }
        };

        // Inject the supplier into the private field 'configuratorSupplier'
        Field supplierField = ModelInterpretationContext.class.getDeclaredField("configuratorSupplier");
        supplierField.setAccessible(true);
        supplierField.set(mic, expectedSupplier);

        // Act: retrieve the supplier via the public method
        Supplier<? extends GenericXMLConfigurator> actualSupplier = mic.getConfiguratorSupplier();

        // Assert: the returned supplier is the same instance we injected
        assertSame(
                "The supplier returned by getConfiguratorSupplier() should be the one set internally",
                expectedSupplier,
                actualSupplier
        );

        // Additionally, verify that the supplier actually creates a GenericXMLConfigurator
        GenericXMLConfigurator configurator = actualSupplier.get();
        assertNotNull("Configurator supplied by the supplier should not be null", configurator);
        assertTrue(
                "Configurator should be an instance of GenericXMLConfigurator",
                configurator instanceof GenericXMLConfigurator
        );
    }
}
