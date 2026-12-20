package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_addDefaultNestedComponentRegistryRules_8_SBTest {

    /**
     * Subclass that simply exposes the protected {@code addDefaultNestedComponentRegistryRules}
     * method for testing.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        void invokeAddDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            super.addDefaultNestedComponentRegistryRules(registry);
        }
    }

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange: an empty registry
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Sanity‑check that the registry is indeed empty – a lookup for a random component name must return null
        assertNull("Registry should be empty before the call", registry.getComponentClass("anyComponent"));

        // Act: invoke the method under test
        new TestConfigurator().invokeAddDefaultNestedComponentRegistryRules(registry);

        // Assert: the registry must still be empty (the default implementation does nothing)
        assertNull("Registry should remain empty after the call", registry.getComponentClass("anyComponent"));
    }
}
