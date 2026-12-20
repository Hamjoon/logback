package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Test suite for {@link SSLNestedComponentRegistryRules}.
 *
 * <p>This class verifies that the static method
 * {@code addDefaultNestedComponentRegistryRules} correctly registers all expected
 * host‑property‑component triples in a {@link DefaultNestedComponentRegistry}.
 *
 * <p>In addition to the normal (happy‑path) verification, the suite also checks
 * edge‑case behaviour such as passing a {@code null} registry and invoking the
 * registration method multiple times.</p>
 */
public class SSLNestedComponentRegistryRulesTest {

    /**
     * Helper that creates a fresh {@link DefaultNestedComponentRegistry},
     * registers the default SSL rules and then returns the registry.
     */
    private DefaultNestedComponentRegistry createAndPopulateRegistry() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        return registry;
    }

    /**
     * Verify that each expected host‑property‑component triple is present after
     * registration.
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRules_registersAllMappings() {
        DefaultNestedComponentRegistry registry = createAndPopulateRegistry();

        // SSLComponent → ssl → SSLConfiguration
        assertEquals(SSLConfiguration.class,
                registry.findDefaultComponentType(SSLComponent.class, "ssl"));

        // SSLConfiguration → parameters → SSLParametersConfiguration
        assertEquals(SSLParametersConfiguration.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "parameters"));

        // SSLConfiguration → keyStore → KeyStoreFactoryBean
        assertEquals(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyStore"));

        // SSLConfiguration → trustStore → KeyStoreFactoryBean
        assertEquals(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustStore"));

        // SSLConfiguration → keyManagerFactory → KeyManagerFactoryFactoryBean
        assertEquals(KeyManagerFactoryFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"));

        // SSLConfiguration → trustManagerFactory → TrustManagerFactoryFactoryBean
        assertEquals(TrustManagerFactoryFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"));

        // SSLConfiguration → secureRandom → SecureRandomFactoryBean
        assertEquals(SecureRandomFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom"));
    }

    /**
     * Ensure that querying an unknown host/property returns {@code null}
     * rather than throwing an exception.
     */
    @Test
    public void testFindDefaultComponentType_unknownMapping_returnsNull() {
        DefaultNestedComponentRegistry registry = createAndPopulateRegistry();

        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "nonExistingProperty"));
        assertNull(registry.findDefaultComponentType(String.class, "ssl"));
    }

    /**
     * Passing a {@code null} registry to the static method should result in a
     * {@link NullPointerException}. This mirrors the contract of the method
     * (it dereferences the argument immediately).
     */
    @Test(expected = NullPointerException.class)
    public void testAddDefaultNestedComponentRegistryRules_nullRegistry_throwsNPE() {
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
    }

    /**
     * Calling the registration method more than once on the same registry
     * should not corrupt previously added mappings. The method is idempotent
     * with respect to the expected entries.
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRules_multipleInvocations_idempotent() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // first registration
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // second registration – should succeed without exception
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // Verify that the mappings are still correct after the second call
        assertEquals(SSLConfiguration.class,
                registry.findDefaultComponentType(SSLComponent.class, "ssl"));
        assertEquals(SSLParametersConfiguration.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "parameters"));
        // (other mappings are implicitly verified by the previous test; a few
        // representative checks are sufficient here)
    }
}
