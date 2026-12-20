package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import org.junit.Test;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getConfiguratorSupplier_32_STest {

    @Test
    public void testGetConfiguratorSupplier() {
        // Arrange: create a real Context and a fresh ModelInterpretationContext
        Context context = new ContextBase();
        // ModelInterpretationContext does not have a no‑arg constructor; use the one that accepts a Context
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act: obtain the supplier and create a configurator instance
        Supplier<? extends GenericXMLConfigurator> supplier = mic.getConfiguratorSupplier();

        // Assert: supplier must not be null
        assertNotNull("Supplier should not be null", supplier);

        // The supplier should produce a non‑null configurator
        GenericXMLConfigurator configurator = supplier.get();
        assertNotNull("Configurator supplied by the supplier should not be null", configurator);

        // The configurator must be an instance of GenericXMLConfigurator (or a subclass)
        assertTrue("Configurator should be a GenericXMLConfigurator",
                configurator instanceof GenericXMLConfigurator);

        // The configurator must have the same Context that we injected into the MIC
        assertSame("Configurator's context must be the same as the one set on the MIC",
                context, configurator.getContext());
    }
}
