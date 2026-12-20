package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_addDefaultNestedComponentRegistryRules_8_SBTest {

    /**
     * Subclass that makes the protected {@code addDefaultNestedComponentRegistryRules}
     * method visible for testing and provides a no‑op implementation of the abstract
     * {@code setImplicitRuleSupplier} method required by {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op: the tests do not need any implicit rule handling.
        }

        void exposeAddDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            super.addDefaultNestedComponentRegistryRules(registry);
        }
    }

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange: create a registry and register a dummy component rule.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.addComponentRule("dummy", Object.class);

        // Verify that the dummy rule is present before invoking the method under test.
        assertEquals("Dummy rule should be registered before the call",
                Object.class, registry.getComponentClass("dummy"));

        TestConfigurator configurator = new TestConfigurator();

        // Act: invoke the method under test.
        configurator.exposeAddDefaultNestedComponentRegistryRules(registry);

        // Assert: the registry must still contain the dummy rule.
        assertEquals("Dummy rule should still be present after invoking the method",
                Object.class, registry.getComponentClass("dummy"));
    }
}
