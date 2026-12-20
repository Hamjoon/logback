package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLNestedComponentRegistryRulesTest {

    /**
     * Verify that all expected host‑property‑component triples are registered
     * after invoking {@link SSLNestedComponentRegistryRules#addDefaultNestedComponentRegistryRules}.
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRulesAddsAllMappings() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // invoke the method under test
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // 1. SSLComponent -> "ssl" -> SSLConfiguration
        assertEquals(SSLConfiguration.class,
                registry.findDefaultComponentType(SSLComponent.class, "ssl"));

        // 2. SSLConfiguration -> "parameters" -> SSLParametersConfiguration
        assertEquals(SSLParametersConfiguration.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "parameters"));

        // 3. SSLConfiguration -> "keyStore" -> KeyStoreFactoryBean
        assertEquals(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyStore"));

        // 4. SSLConfiguration -> "trustStore" -> KeyStoreFactoryBean
        assertEquals(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustStore"));

        // 5. SSLConfiguration -> "keyManagerFactory" -> KeyManagerFactoryFactoryBean
        assertEquals(KeyManagerFactoryFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"));

        // 6. SSLConfiguration -> "trustManagerFactory" -> TrustManagerFactoryFactoryBean
        assertEquals(TrustManagerFactoryFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"));

        // 7. SSLConfiguration -> "secureRandom" -> SecureRandomFactoryBean
        assertEquals(SecureRandomFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom"));
    }

    /**
     * Verify that the tag based lookup works for the primary “ssl” tag.
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRulesFindByTag() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // The tag “ssl” should resolve to SSLConfiguration (the component class
        // associated with the SSLComponent host).
        assertEquals(SSLConfiguration.class,
                registry.findDefaultComponentTypeByTag("ssl"));
    }

    /**
     * Passing a {@code null} registry must result in a {@link NullPointerException}
     * because the method attempts to invoke {@code add} on the supplied argument.
     */
    @Test(expected = NullPointerException.class)
    public void testAddDefaultNestedComponentRegistryRulesNullRegistryThrowsNPE() {
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
    }

    /**
     * The method should be safe to call more than once on the same registry.
     * The second call must leave the existing mappings unchanged and must not
     * throw any exception.
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRulesIdempotent() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // first call
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // second call – should not fail
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // Verify a couple of mappings are still correct after the second call
        assertEquals(SSLConfiguration.class,
                registry.findDefaultComponentType(SSLComponent.class, "ssl"));
        assertEquals(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyStore"));
    }

    /**
     * Ensure that look‑ups for non‑registered host/property pairs return {@code null}
     * rather than throwing an unexpected exception.
     */
    @Test
    public void testFindDefaultComponentTypeReturnsNullForUnknownMapping() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // No mapping for this combination – expect null
        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "nonexistent"));
    }
}
