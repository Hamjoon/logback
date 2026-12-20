package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;

public class SSLNestedComponentRegistryRulesTest {

    /**
     * Helper method that verifies a single mapping inside the registry.
     */
    private void assertMapping(DefaultNestedComponentRegistry registry,
                               Class<?> hostClass,
                               String propertyName,
                               Class<?> expectedComponentClass) {
        Class<?> actual = registry.findDefaultComponentType(hostClass, propertyName);
        assertNotNull("Mapping for hostClass=" + hostClass.getName()
                + " propertyName=" + propertyName + " should not be null", actual);
        assertEquals("Component class for hostClass=" + hostClass.getName()
                + " propertyName=" + propertyName + " is not as expected",
                expectedComponentClass, actual);
    }

    /**
     * Verify that the static method correctly registers all expected component
     * mappings in a fresh DefaultNestedComponentRegistry instance.
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRules_basic() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // invoke the method under test
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // verify each expected registration
        assertMapping(registry, SSLComponent.class, "ssl", SSLConfiguration.class);
        assertMapping(registry, SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        assertMapping(registry, SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        assertMapping(registry, SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        assertMapping(registry, SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        assertMapping(registry, SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        assertMapping(registry, SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);
    }

    /**
     * Ensure that passing a {@code null} registry results in a NullPointerException.
     */
    @Test(expected = NullPointerException.class)
    public void testAddDefaultNestedComponentRegistryRules_nullRegistry() {
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
    }

    /**
     * Calling the method twice on the same registry should not change the
     * resulting mappings (they should remain the same and no exception should be thrown).
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRules_idempotent() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // first call
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // second call – should be safe
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // verify mappings are still present and correct
        assertMapping(registry, SSLComponent.class, "ssl", SSLConfiguration.class);
        assertMapping(registry, SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        assertMapping(registry, SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        assertMapping(registry, SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        assertMapping(registry, SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        assertMapping(registry, SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        assertMapping(registry, SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);
    }

    /**
     * Verify that the {@code duplicate} method correctly copies all registered
     * component rules to another registry instance.
     */
    @Test
    public void testDuplicateCopiesAllMappings() {
        DefaultNestedComponentRegistry source = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(source);

        DefaultNestedComponentRegistry copy = new DefaultNestedComponentRegistry();
        source.duplicate(copy);

        // The copy should now contain the same mappings as the source.
        assertMapping(copy, SSLComponent.class, "ssl", SSLConfiguration.class);
        assertMapping(copy, SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        assertMapping(copy, SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        assertMapping(copy, SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        assertMapping(copy, SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        assertMapping(copy, SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        assertMapping(copy, SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);
    }
}
