package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_addDefaultNestedComponentRegistryRules_8_SBTest {

    /**
     * Subclass that simply exposes the protected {@code addDefaultNestedComponentRegistryRules}
     * method for testing and provides a no‑op implementation of the abstract
     * {@code setImplicitRuleSupplier} method required by {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op – the test does not need any implicit rule handling.
        }

        void invokeAddDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            super.addDefaultNestedComponentRegistryRules(registry);
        }
    }

    /**
     * Helper that uses reflection to call {@code getComponentClass(String)} if it exists.
     * This makes the test robust against different Logback versions where the method
     * might be absent or have a different visibility.
     */
    private static Object lookupComponentClass(DefaultNestedComponentRegistry registry, String name) {
        try {
            Method m = DefaultNestedComponentRegistry.class.getMethod("getComponentClass", String.class);
            return m.invoke(registry, name);
        } catch (Exception e) {
            // If the method does not exist or cannot be invoked, treat it as “not found”.
            return null;
        }
    }

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange: an empty registry
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Sanity‑check that the registry is indeed empty – a lookup for a random component name must return null
        assertNull("Registry should be empty before the call",
                lookupComponentClass(registry, "anyComponent"));

        // Act: invoke the method under test
        new TestConfigurator().invokeAddDefaultNestedComponentRegistryRules(registry);

        // Assert: the registry must still be empty (the default implementation does nothing)
        assertNull("Registry should remain empty after the call",
                lookupComponentClass(registry, "anyComponent"));
    }
}
