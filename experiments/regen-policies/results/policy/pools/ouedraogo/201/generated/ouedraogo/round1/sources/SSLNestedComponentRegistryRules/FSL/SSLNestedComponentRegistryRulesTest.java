package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SSLNestedComponentRegistryRules}.
 *
 * The tests verify that the static method {@code addDefaultNestedComponentRegistryRules}
 * correctly registers the expected host‑property‑component triples in a
 * {@link DefaultNestedComponentRegistry}.  Additional checks cover the behaviour
 * of {@link DefaultNestedComponentRegistry#duplicate(DefaultNestedComponentRegistry)},
 * handling of unknown mappings and the reaction to a {@code null} argument.
 */
public class SSLNestedComponentRegistryRulesTest {

    /**
     * Helper that creates a fresh registry and populates it using the
     * {@code SSLNestedComponentRegistryRules} utility.
     */
    private DefaultNestedComponentRegistry createPopulatedRegistry() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        return registry;
    }

    @Test
    public void shouldRegisterAllExpectedMappings() {
        DefaultNestedComponentRegistry registry = createPopulatedRegistry();

        // 1. SSLComponent → SSLConfiguration (property name "ssl")
        assertEquals(SSLConfiguration.class,
                registry.findDefaultComponentType(SSLComponent.class, "ssl"));

        // 2. SSLConfiguration → SSLParametersConfiguration (property name "parameters")
        assertEquals(SSLParametersConfiguration.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "parameters"));

        // 3. SSLConfiguration → KeyStoreFactoryBean (property name "keyStore")
        assertEquals(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyStore"));

        // 4. SSLConfiguration → KeyStoreFactoryBean (property name "trustStore")
        assertEquals(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustStore"));

        // 5. SSLConfiguration → KeyManagerFactoryFactoryBean (property name "keyManagerFactory")
        assertEquals(KeyManagerFactoryFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"));

        // 6. SSLConfiguration → TrustManagerFactoryFactoryBean (property name "trustManagerFactory")
        assertEquals(TrustManagerFactoryFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"));

        // 7. SSLConfiguration → SecureRandomFactoryBean (property name "secureRandom")
        assertEquals(SecureRandomFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom"));
    }

    @Test
    public void shouldReturnNullForUnknownMappings() {
        DefaultNestedComponentRegistry registry = createPopulatedRegistry();

        // Unknown host class
        assertNull(registry.findDefaultComponentType(String.class, "anyProperty"));

        // Known host but unknown property
        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "nonExistingProperty"));
    }

    @Test
    public void findDefaultComponentTypeByTagShouldReturnNullWhenNoTagRegistered() {
        // The current rules do not register any tag → the method must return null
        DefaultNestedComponentRegistry registry = createPopulatedRegistry();
        assertNull(registry.findDefaultComponentTypeByTag("ssl"));
        assertNull(registry.findDefaultComponentTypeByTag("parameters"));
    }

    @Test
    public void duplicateShouldCopyAllMappingsToAnotherRegistry() {
        DefaultNestedComponentRegistry source = createPopulatedRegistry();
        DefaultNestedComponentRegistry target = new DefaultNestedComponentRegistry();

        // Before duplication the target must not contain any of the mappings
        assertNull(target.findDefaultComponentType(SSLComponent.class, "ssl"));

        // Perform duplication
        source.duplicate(target);

        // After duplication the target must contain the same mappings as the source
        assertEquals(SSLConfiguration.class,
                target.findDefaultComponentType(SSLComponent.class, "ssl"));
        assertEquals(SSLParametersConfiguration.class,
                target.findDefaultComponentType(SSLConfiguration.class, "parameters"));
        assertEquals(KeyStoreFactoryBean.class,
                target.findDefaultComponentType(SSLConfiguration.class, "keyStore"));
        assertEquals(KeyStoreFactoryBean.class,
                target.findDefaultComponentType(SSLConfiguration.class, "trustStore"));
        assertEquals(KeyManagerFactoryFactoryBean.class,
                target.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"));
        assertEquals(TrustManagerFactoryFactoryBean.class,
                target.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"));
        assertEquals(SecureRandomFactoryBean.class,
                target.findDefaultComponentType(SSLConfiguration.class, "secureRandom"));
    }

    @Test(expected = NullPointerException.class)
    public void addDefaultNestedComponentRegistryRulesShouldThrowWhenRegistryIsNull() {
        // The implementation does not guard against a null argument,
        // therefore a NullPointerException is expected.
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
    }

    @Test
    public void invokingAddTwiceShouldLeaveMappingsUnchanged() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // First registration
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        Class<?> first = registry.findDefaultComponentType(SSLComponent.class, "ssl");

        // Second registration (should be idempotent)
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        Class<?> second = registry.findDefaultComponentType(SSLComponent.class, "ssl");

        assertSame(first, second);
        // Spot‑check another mapping to be sure the whole set is still present
        assertEquals(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustStore"));
    }
}
