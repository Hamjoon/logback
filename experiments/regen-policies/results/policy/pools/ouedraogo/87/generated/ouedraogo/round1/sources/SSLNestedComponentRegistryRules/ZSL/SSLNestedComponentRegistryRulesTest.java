package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLNestedComponentRegistryRulesTest {

    /**
     * Verify that {@link SSLNestedComponentRegistryRules#addDefaultNestedComponentRegistryRules}
     * registers all expected host/property/component triples.
     */
    @Test
    public void testAddDefaultRulesAddsExpectedMappings() {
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
     * The {@code findDefaultComponentTypeByTag} method should resolve a tag name to the
     * component class that was registered for that tag. For the rules we add, the
     * only explicit tag is {@code "ssl"} which maps to {@link SSLConfiguration}.
     */
    @Test
    public void testFindDefaultComponentTypeByTag() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // known tag
        Class<?> typeForSslTag = registry.findDefaultComponentTypeByTag("ssl");
        assertNotNull(typeForSslTag);
        assertEquals(SSLConfiguration.class, typeForSslTag);

        // unknown tag should return null
        assertNull(registry.findDefaultComponentTypeByTag("nonExistentTag"));
    }

    /**
     * Verify that {@code duplicate} creates a shallow copy of the registry.
     * The copy must contain the same mappings, and further modifications to the
     * copy must not affect the original.
     */
    @Test
    public void testDuplicateCreatesIndependentCopy() {
        DefaultNestedComponentRegistry original = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(original);

        DefaultNestedComponentRegistry copy = new DefaultNestedComponentRegistry();
        original.duplicate(copy);

        // The copy should have the same mappings as the original
        assertEquals(SSLConfiguration.class,
                copy.findDefaultComponentType(SSLComponent.class, "ssl"));
        assertEquals(SSLParametersConfiguration.class,
                copy.findDefaultComponentType(SSLConfiguration.class, "parameters"));

        // Add an extra mapping only to the copy
        copy.add(SSLConfiguration.class, "extra", String.class);

        // The extra mapping must be visible in the copy
        assertEquals(String.class,
                copy.findDefaultComponentType(SSLConfiguration.class, "extra"));

        // ...but must not be visible in the original
        assertNull(original.findDefaultComponentType(SSLConfiguration.class, "extra"));
    }

    /**
     * The static method should defensively reject a {@code null} registry.
     * This behaviour is not documented, but a {@link NullPointerException}
     * is the most sensible outcome for a null argument.
     */
    @Test(expected = NullPointerException.class)
    public void testAddDefaultRulesRejectsNullRegistry() {
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
    }

    /**
     * Ensure that invoking the method multiple times does not corrupt the registry.
     * The same mappings should be present after repeated invocations.
     */
    @Test
    public void testIdempotentAddDefaultRules() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // first invocation
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // second invocation – should simply overwrite the same entries
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // Verify a few representative mappings
        assertThat(registry.findDefaultComponentType(SSLComponent.class, "ssl"),
                is(equalTo(SSLConfiguration.class)));
        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "keyStore"),
                is(equalTo(KeyStoreFactoryBean.class)));
    }
}
