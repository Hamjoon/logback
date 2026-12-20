package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SSLNestedComponentRegistryRules}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic registration of all expected host‑property‑component triples.</li>
 *   <li>Idempotency – invoking the rule method more than once does not alter the registry.</li>
 *   <li>Behaviour when a {@code null} registry is supplied.</li>
 *   <li>Correctness of {@link DefaultNestedComponentRegistry#duplicate(DefaultNestedComponentRegistry)}.</li>
 *   <li>Lookup of an unknown property/tag returning {@code null}.</li>
 * </ul>
 */
public class SSLNestedComponentRegistryRulesTest {

    /**
     * Helper that asserts a single registration entry.
     */
    private void assertRegistration(DefaultNestedComponentRegistry registry,
                                    Class<?> hostClass,
                                    String propertyName,
                                    Class<?> expectedComponentClass) {
        Class<?> actual = registry.findDefaultComponentType(hostClass, propertyName);
        assertEquals("Component class registered for [" + hostClass.getSimpleName()
                + "." + propertyName + "] is not as expected.", expectedComponentClass, actual);
    }

    @Test
    public void testAddDefaultNestedComponentRegistryRules_basic() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // invoke the method under test
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // verify each expected mapping
        assertRegistration(registry, SSLComponent.class, "ssl", SSLConfiguration.class);
        assertRegistration(registry, SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        assertRegistration(registry, SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        assertRegistration(registry, SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        assertRegistration(registry, SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        assertRegistration(registry, SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        assertRegistration(registry, SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);
    }

    @Test
    public void testAddDefaultNestedComponentRegistryRules_idempotent() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // first registration
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // second registration – should not corrupt or duplicate entries
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // same assertions as the basic test
        assertRegistration(registry, SSLComponent.class, "ssl", SSLConfiguration.class);
        assertRegistration(registry, SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        assertRegistration(registry, SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        assertRegistration(registry, SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        assertRegistration(registry, SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        assertRegistration(registry, SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        assertRegistration(registry, SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);
    }

    @Test(expected = NullPointerException.class)
    public void testAddDefaultNestedComponentRegistryRules_nullRegistry() {
        // Passing a null registry must result in a NPE (registry.add would be invoked on null)
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
    }

    @Test
    public void testDuplicateRegistry_copiesAllMappings() {
        DefaultNestedComponentRegistry source = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(source);

        DefaultNestedComponentRegistry copy = new DefaultNestedComponentRegistry();
        copy.duplicate(source); // should copy every entry without throwing

        // verify that the copy contains exactly the same registrations
        assertRegistration(copy, SSLComponent.class, "ssl", SSLConfiguration.class);
        assertRegistration(copy, SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        assertRegistration(copy, SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        assertRegistration(copy, SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        assertRegistration(copy, SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        assertRegistration(copy, SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        assertRegistration(copy, SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);
    }

    @Test
    public void testFindDefaultComponentType_unknownProperty_returnsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // lookup a property that has never been registered
        Class<?> result = registry.findDefaultComponentType(SSLConfiguration.class, "nonExistentProperty");
        assertNull("Lookup of an unknown property should return null.", result);
    }

    @Test
    public void testFindDefaultComponentTypeByTag_unknownTag_returnsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // The current rules do not register any tag‑based entries, so any arbitrary tag should be unknown
        String unknownTag = "someRandomTag";
        String result = registry.findDefaultComponentTypeByTag(unknownTag);
        assertNull("Lookup of an unknown tag should return null.", result);
    }
}
