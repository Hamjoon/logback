package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;

public class SSLNestedComponentRegistryRulesTest {

    /**
     * Verify that {@link SSLNestedComponentRegistryRules#addDefaultNestedComponentRegistryRules}
     * registers every expected (hostClass, propertyName) → componentClass mapping.
     */
    @Test
    public void testAddDefaultRulesRegistersAllMappings() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // invoke the method under test
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // 1. SSLComponent → "ssl" → SSLConfiguration
        assertEquals(SSLConfiguration.class,
                registry.findDefaultComponentType(SSLComponent.class, "ssl"));

        // 2. SSLConfiguration → "parameters" → SSLParametersConfiguration
        assertEquals(SSLParametersConfiguration.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "parameters"));

        // 3. SSLConfiguration → "keyStore" → KeyStoreFactoryBean
        assertEquals(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyStore"));

        // 4. SSLConfiguration → "trustStore" → KeyStoreFactoryBean
        assertEquals(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustStore"));

        // 5. SSLConfiguration → "keyManagerFactory" → KeyManagerFactoryFactoryBean
        assertEquals(KeyManagerFactoryFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"));

        // 6. SSLConfiguration → "trustManagerFactory" → TrustManagerFactoryFactoryBean
        assertEquals(TrustManagerFactoryFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"));

        // 7. SSLConfiguration → "secureRandom" → SecureRandomFactoryBean
        assertEquals(SecureRandomFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom"));

        // sanity check – unknown mapping should return null
        assertNull(registry.findDefaultComponentType(String.class, "unknown"));
    }

    /**
     * Adding the default rules a second time must not corrupt the registry.
     * The {@code add} method of {@link DefaultNestedComponentRegistry} silently
     * overwrites an existing entry, therefore the resulting mapping must stay
     * identical.
     */
    @Test
    public void testAddDefaultRulesIdempotent() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // first registration
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // capture the state after first registration
        Class<?> first = registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom");

        // second registration – should not change the mapping
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        Class<?> second = registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom");

        assertSame(first, second);
    }

    /**
     * The static helper should throw a {@link NullPointerException} when a
     * {@code null} registry is supplied – this matches the behaviour of the
     * underlying {@code add} calls.
     */
    @Test(expected = NullPointerException.class)
    public void testAddDefaultRulesNullRegistryThrowsNPE() {
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
    }

    /**
     * Verify that {@link DefaultNestedComponentRegistry#duplicate(DefaultNestedComponentRegistry)}
     * correctly copies the mappings added by {@code addDefaultNestedComponentRegistryRules}.
     */
    @Test
    public void testDuplicateCopiesAllMappings() {
        DefaultNestedComponentRegistry source = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(source);

        DefaultNestedComponentRegistry target = new DefaultNestedComponentRegistry();
        target.duplicate(source);

        // after duplication the target must contain the same entries as the source
        assertEquals(source.findDefaultComponentType(SSLComponent.class, "ssl"),
                target.findDefaultComponentType(SSLComponent.class, "ssl"));
        assertEquals(source.findDefaultComponentType(SSLConfiguration.class, "parameters"),
                target.findDefaultComponentType(SSLConfiguration.class, "parameters"));
        assertEquals(source.findDefaultComponentType(SSLConfiguration.class, "keyStore"),
                target.findDefaultComponentType(SSLConfiguration.class, "keyStore"));
        assertEquals(source.findDefaultComponentType(SSLConfiguration.class, "trustStore"),
                target.findDefaultComponentType(SSLConfiguration.class, "trustStore"));
        assertEquals(source.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"),
                target.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"));
        assertEquals(source.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"),
                target.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"));
        assertEquals(source.findDefaultComponentType(SSLConfiguration.class, "secureRandom"),
                target.findDefaultComponentType(SSLConfiguration.class, "secureRandom"));
    }
}
