package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;

/**
 * Tests for {@link SSLNestedComponentRegistryRules#addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry)}.
 *
 * The test verifies that after invoking the static method the registry contains at least one
 * known SSL‑related component (e.g. the "ssl" element).  The exact set of components is defined
 * by Logback and may evolve, therefore the test only asserts the presence of a non‑null entry
 * for the primary "ssl" component.
 */
public class SSLNestedComponentRegistryRules_addDefaultNestedComponentRegistryRules_1_STest {

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange: create a fresh registry instance.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Act: invoke the method under test.
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // Assert: the registry must now know the "ssl" component.
        // The DefaultNestedComponentRegistry API provides getComponentClass(String) for lookup.
        Class<?> sslComponentClass = registry.getComponentClass("ssl");
        assertNotNull("The registry should contain a mapping for the 'ssl' component after adding defaults.", sslComponentClass);
    }
}
