package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;

public class SSLNestedComponentRegistryRulesTest {

    /**
     * Verify that the static helper registers **all** expected host‑property‑component
     * triples.  The {@link DefaultNestedComponentRegistry#findDefaultComponentType(Class, String)}
     * method is the only public way to inspect the internal map, therefore we use it
     * for each rule that the production code adds.
     */
    @Test
    public void shouldRegisterAllDefaultMappings() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // 1. top‑level “ssl” element for SSLComponent
        assertEquals(SSLConfiguration.class,
                registry.findDefaultComponentType(SSLComponent.class, "ssl"));

        // 2. nested elements inside SSLConfiguration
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
     * The method is intended to be safe to call more than once (e.g. when a
     * configuration file is re‑loaded).  Calling it twice must leave the
     * registry in the same state – the stored class objects must be identical.
     */
    @Test
    public void addDefaultRulesIsIdempotent() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // first registration
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        Class<?> first = registry.findDefaultComponentType(SSLComponent.class, "ssl");

        // second registration – should not replace the existing entry
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        Class<?> second = registry.findDefaultComponentType(SSLComponent.class, "ssl");

        assertSame("The class reference must be identical after a second registration", first, second);
    }

    /**
     * The implementation does not guard against a {@code null} argument.
     * Passing {@code null} should therefore result in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void addDefaultRulesWithNullRegistryThrows() {
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
    }

    /**
     * Any tag that has not been registered must resolve to {@code null}
     * via {@link DefaultNestedComponentRegistry#findDefaultComponentTypeByTag(String)}.
     */
    @Test
    public void unknownTagReturnsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        assertNull("Unregistered tag should return null",
                registry.findDefaultComponentTypeByTag("nonexistent"));
    }
}
