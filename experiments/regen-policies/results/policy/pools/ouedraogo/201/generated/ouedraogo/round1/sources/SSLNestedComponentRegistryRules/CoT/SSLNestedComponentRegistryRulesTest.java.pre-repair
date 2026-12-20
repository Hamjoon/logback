package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLNestedComponentRegistryRulesTest {

    /** 
     * 1. Verify that the public method signature is as expected.
     *    (This is a compile‑time check, but we also expose it via reflection for completeness.)
     */
    @Test
    public void testMethodSignatureExists() throws NoSuchMethodException {
        Class<?> clazz = SSLNestedComponentRegistryRules.class;
        assertNotNull("Class must be loadable", clazz);
        // static public void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry)
        assertNotNull("Method must exist",
                clazz.getMethod("addDefaultNestedComponentRegistryRules", DefaultNestedComponentRegistry.class));
    }

    /**
     * 2. Basic functional test – after invoking the rule‑adding method,
     *    the registry must contain the expected host‑property‑component triples.
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRulesAddsAllMappings() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // pre‑condition: registry does not know any of the mappings
        assertNull(registry.findDefaultComponentType(SSLComponent.class, "ssl"));
        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "parameters"));
        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "keyStore"));
        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "trustStore"));
        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"));
        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"));
        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom"));

        // invoke the method under test
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // verify each mapping
        assertEquals(SSLConfiguration.class,
                registry.findDefaultComponentType(SSLComponent.class, "ssl"));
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

    /**
     * 3. Edge case – passing a {@code null} registry should result in a
     *    {@link NullPointerException}. The method does not guard against null,
     *    so the NPE is expected from the attempted call to {@code registry.add(...)}.
     */
    @Test(expected = NullPointerException.class)
    public void testAddDefaultNestedComponentRegistryRulesWithNullRegistry() {
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
    }

    /**
     * 4. Idempotence test – calling the rule‑adding method more than once must
     *    not disturb the previously stored mappings. The {@code DefaultNestedComponentRegistry}
     *    implementation permits re‑adding the same triple; we simply verify that the
     *    lookup result remains identical after a second invocation.
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRulesIdempotent() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // first invocation
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        Class<?> firstLookup = registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom");
        assertEquals(SecureRandomFactoryBean.class, firstLookup);

        // second invocation – should not change the mapping
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        Class<?> secondLookup = registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom");
        assertEquals(SecureRandomFactoryBean.class, secondLookup);
        assertSame("Mapping object must stay the same after re‑adding",
                firstLookup, secondLookup);
    }

    /**
     * 5. Negative lookup – ensure that unknown host/property combinations return {@code null}.
     *    This confirms that the registry is not polluted with unexpected entries.
     */
    @Test
    public void testFindDefaultComponentTypeReturnsNullForUnknownCombination() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // unknown host class
        assertNull(registry.findDefaultComponentType(String.class, "ssl"));
        // known host but unknown property
        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "nonExistingProperty"));
    }
}
