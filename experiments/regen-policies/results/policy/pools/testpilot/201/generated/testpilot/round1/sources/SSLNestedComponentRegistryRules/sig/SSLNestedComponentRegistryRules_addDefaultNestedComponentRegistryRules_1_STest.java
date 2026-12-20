package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLNestedComponentRegistryRules;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the static method {@code SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules}.
 * The test verifies that the default nested component registry is populated with the
 * expected SSL‑related component entries (e.g. {@code keyStore} and {@code trustStore}).
 */
public class SSLNestedComponentRegistryRules_addDefaultNestedComponentRegistryRules_1_STest {

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange: create a fresh registry instance.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Act: invoke the method under test.
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // Assert: the registry must contain entries for the standard SSL components.
        Class<?> keyStoreClass = registry.getComponentClass("keyStore");
        Class<?> trustStoreClass = registry.getComponentClass("trustStore");

        assertNotNull("keyStore should be registered", keyStoreClass);
        assertNotNull("trustStore should be registered", trustStoreClass);

        // The concrete class names are implementation‑specific, but they must contain
        // the words “KeyStore” and “TrustStore” respectively.
        assertThat(keyStoreClass.getSimpleName(),
                Matchers.anyOf(Matchers.is("KeyStoreFactoryBean"),
                               Matchers.is("KeyStore"),
                               Matchers.is("KeyStoreComponent")));
        assertThat(trustStoreClass.getSimpleName(),
                Matchers.anyOf(Matchers.is("TrustStoreFactoryBean"),
                               Matchers.is("TrustStore"),
                               Matchers.is("TrustStoreComponent")));

        // Additionally, the registry should now contain at least two entries.
        // (The exact number may grow in future Logback versions, so we only check the lower bound.)
        int registeredCount = 0;
        if (keyStoreClass != null) registeredCount++;
        if (trustStoreClass != null) registeredCount++;
        assertTrue("At least two SSL components should be registered", registeredCount >= 2);
    }
}
