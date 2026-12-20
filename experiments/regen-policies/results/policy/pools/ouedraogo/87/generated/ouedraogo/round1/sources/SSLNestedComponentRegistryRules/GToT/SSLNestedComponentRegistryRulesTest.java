package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SSLNestedComponentRegistryRules}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal registration of all expected component mappings.</li>
 *   <li>Verification that the registry can be queried for the registered mappings.</li>
 *   <li>Edge‑case handling such as a {@code null} registry argument.</li>
 *   <li>Idempotency – invoking the rule method multiple times does not corrupt the registry.</li>
 * </ul>
 */
public class SSLNestedComponentRegistryRulesTest {

    /**
     * Helper that creates a fresh {@link DefaultNestedComponentRegistry},
     * applies the SSL rules and returns the populated registry.
     */
    private DefaultNestedComponentRegistry createAndPopulateRegistry() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        return registry;
    }

    /** ------------------------------------------------------------
     *  Basic happy‑path test – after registration each host/property
     *  pair must resolve to the expected component class.
     *  ------------------------------------------------------------ */
    @Test
    public void testAddDefaultNestedComponentRegistryRules_registersAllMappings() {
        DefaultNestedComponentRegistry registry = createAndPopulateRegistry();

        // Verify tag based lookup
        assertEquals(SSLConfiguration.class,
                registry.findDefaultComponentTypeByTag("ssl"));

        // Verify host/property based lookups
        assertEquals(SSLParametersConfiguration.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "parameters"));
        assertEquals(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyStore"));
        assertEquals(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustStore"));
        assertEquals(KeyManagerFactoryFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"));
        assertEquals(TrustManagerFactoryFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"));
        assertEquals(SecureRandomFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom"));
    }

    /** ------------------------------------------------------------
     *  Edge case: passing a null registry should result in a
     *  NullPointerException (the method dereferences the argument).
     *  ------------------------------------------------------------ */
    @Test(expected = NullPointerException.class)
    public void testAddDefaultNestedComponentRegistryRules_nullRegistry_throwsNPE() {
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
    }

    /** ------------------------------------------------------------
     *  Idempotency test – invoking the rule method twice must leave
     *  the registry in a consistent state (no exceptions and mappings
     *  remain correct).
     *  ------------------------------------------------------------ */
    @Test
    public void testAddDefaultNestedComponentRegistryRules_idempotentInvocation() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // first invocation
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // second invocation – should not throw or corrupt the registry
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // Re‑use the same assertions as the basic test to ensure integrity
        assertEquals(SSLConfiguration.class,
                registry.findDefaultComponentTypeByTag("ssl"));
        assertEquals(SSLParametersConfiguration.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "parameters"));
        assertEquals(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyStore"));
        assertEquals(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustStore"));
        assertEquals(KeyManagerFactoryFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"));
        assertEquals(TrustManagerFactoryFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"));
        assertEquals(SecureRandomFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom"));
    }

    /** ------------------------------------------------------------
     *  Additional sanity check – querying a non‑registered host/property
     *  must return {@code null}.
     *  ------------------------------------------------------------ */
    @Test
    public void testFindDefaultComponentType_unknownMapping_returnsNull() {
        DefaultNestedComponentRegistry registry = createAndPopulateRegistry();

        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "nonExistentProperty"));
        assertNull(registry.findDefaultComponentTypeByTag("unknownTag"));
    }
}
