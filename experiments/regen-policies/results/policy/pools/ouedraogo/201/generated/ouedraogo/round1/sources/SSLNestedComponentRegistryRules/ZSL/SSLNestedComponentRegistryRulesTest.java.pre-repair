package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLNestedComponentRegistryRulesTest {

    /**
     * Verify that {@link SSLNestedComponentRegistryRules#addDefaultNestedComponentRegistryRules}
     * registers exactly the expected host‑class / property‑name / component‑class triples.
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRulesRegistersAllMappings() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // before registration nothing should be found
        assertNull(registry.findDefaultComponentType(SSLComponent.class, "ssl"));
        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "parameters"));

        // invoke the method under test
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // expected triples (host class, property name, component class)
        Object[][] expected = new Object[][]{
                {SSLComponent.class, "ssl", SSLConfiguration.class},
                {SSLConfiguration.class, "parameters", SSLParametersConfiguration.class},
                {SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class},
                {SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class},
                {SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class},
                {SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class},
                {SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class}
        };

        // verify each mapping is present
        for (Object[] triple : expected) {
            Class<?> host = (Class<?>) triple[0];
            String property = (String) triple[1];
            Class<?> expectedComponent = (Class<?>) triple[2];

            Class<?> actualComponent = registry.findDefaultComponentType(host, property);
            assertNotNull("Mapping for host " + host.getSimpleName() + " and property '" + property + "' should exist", actualComponent);
            assertThat(actualComponent, is(expectedComponent));
        }

        // a random, non‑registered mapping must return null
        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "nonExisting"));
    }

    /**
     * Verify that calling the registration method a second time does not corrupt the registry
     * (the same mappings are retained and no exception is thrown).
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRulesIdempotent() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // second invocation – should simply overwrite with the same values
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // pick a couple of entries to ensure they are still correct
        assertThat(registry.findDefaultComponentType(SSLComponent.class, "ssl"),
                is(SSLConfiguration.class));
        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "keyStore"),
                is(KeyStoreFactoryBean.class));
    }

    /**
     * Verify that {@code duplicate} copies all registrations from a source registry to a target registry.
     */
    @Test
    public void testDuplicateCopiesMappings() {
        DefaultNestedComponentRegistry source = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(source);

        DefaultNestedComponentRegistry copy = new DefaultNestedComponentRegistry();
        // duplicate copies the content of 'source' into 'copy'
        copy.duplicate(source);

        // the copy must contain the same mappings as the source
        assertThat(copy.findDefaultComponentType(SSLComponent.class, "ssl"),
                is(source.findDefaultComponentType(SSLComponent.class, "ssl")));
        assertThat(copy.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"),
                is(source.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory")));
    }

    /**
     * The static method does not guard against a {@code null} argument; a NPE is expected.
     */
    @Test(expected = NullPointerException.class)
    public void testAddDefaultNestedComponentRegistryRulesNullRegistryThrows() {
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
    }
}
