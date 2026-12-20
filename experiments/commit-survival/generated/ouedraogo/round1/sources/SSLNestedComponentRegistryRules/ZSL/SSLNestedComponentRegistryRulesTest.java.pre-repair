package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLNestedComponentRegistryRulesTest {

    /**
     * Verify that {@link SSLNestedComponentRegistryRules#addDefaultNestedComponentRegistryRules}
     * registers the expected host‑property‑component triples.
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // invoke the method under test
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // verify each registration
        assertThat(registry.findDefaultComponentType(SSLComponent.class, "ssl"),
                is((Class<?>) SSLConfiguration.class));

        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "parameters"),
                is((Class<?>) SSLParametersConfiguration.class));

        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "keyStore"),
                is((Class<?>) KeyStoreFactoryBean.class));

        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "trustStore"),
                is((Class<?>) KeyStoreFactoryBean.class));

        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"),
                is((Class<?>) KeyManagerFactoryFactoryBean.class));

        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"),
                is((Class<?>) TrustManagerFactoryFactoryBean.class));

        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom"),
                is((Class<?>) SecureRandomFactoryBean.class));
    }

    /**
     * Adding the same default rules twice must not corrupt the registry.
     * The method is idempotent – the second invocation should leave the
     * registry unchanged and must not throw.
     */
    @Test
    public void testIdempotentAdd() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // second call – should be safe
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // a spot‑check that the mappings are still present
        assertThat(registry.findDefaultComponentType(SSLComponent.class, "ssl"),
                is((Class<?>) SSLConfiguration.class));
        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom"),
                is((Class<?>) SecureRandomFactoryBean.class));
    }

    /**
     * The {@code duplicate} method of {@link DefaultNestedComponentRegistry}
     * should produce an exact copy of the source registry.
     */
    @Test
    public void testDuplicateRegistry() {
        DefaultNestedComponentRegistry source = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(source);

        DefaultNestedComponentRegistry copy = new DefaultNestedComponentRegistry();
        copy.duplicate(source);

        // verify that every mapping from the source is also present in the copy
        assertThat(copy.findDefaultComponentType(SSLComponent.class, "ssl"),
                is((Class<?>) SSLConfiguration.class));
        assertThat(copy.findDefaultComponentType(SSLConfiguration.class, "parameters"),
                is((Class<?>) SSLParametersConfiguration.class));
        assertThat(copy.findDefaultComponentType(SSLConfiguration.class, "keyStore"),
                is((Class<?>) KeyStoreFactoryBean.class));
        assertThat(copy.findDefaultComponentType(SSLConfiguration.class, "trustStore"),
                is((Class<?>) KeyStoreFactoryBean.class));
        assertThat(copy.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"),
                is((Class<?>) KeyManagerFactoryFactoryBean.class));
        assertThat(copy.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"),
                is((Class<?>) TrustManagerFactoryFactoryBean.class));
        assertThat(copy.findDefaultComponentType(SSLConfiguration.class, "secureRandom"),
                is((Class<?>) SecureRandomFactoryBean.class));
    }

    /**
     * Passing a {@code null} registry to the static method should result in a
     * {@link NullPointerException}.  The method does not perform a null check,
     * so the NPE is expected from the first dereference.
     */
    @Test(expected = NullPointerException.class)
    public void testAddWithNullRegistry() {
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
    }
}
