package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_addDefaultNestedComponentRegistryRules_8_SBTest {

    /**
     * Subclass that makes the protected {@code addDefaultNestedComponentRegistryRules}
     * method visible for testing.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        void exposeAddDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            super.addDefaultNestedComponentRegistryRules(registry);
        }
    }

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange: create a registry and register a dummy component rule.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.addComponentRule("dummy", Object.class);
        int sizeBefore = registry.getComponentRules().size();

        TestConfigurator configurator = new TestConfigurator();

        // Act: invoke the method under test.
        configurator.exposeAddDefaultNestedComponentRegistryRules(registry);

        // Assert: the registry must be unchanged – the dummy rule is still present
        // and the size has not been altered.
        int sizeAfter = registry.getComponentRules().size();
        assertEquals("Registry size should remain unchanged after invoking the method",
                sizeBefore, sizeAfter);
        assertTrue("Dummy rule should still be present after invoking the method",
                registry.getComponentRules().containsKey("dummy"));
    }
}
