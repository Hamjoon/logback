package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLNestedComponentRegistryRulesTest {

    /**
     * Helper that creates a fresh registry and populates it using the
     * {@link SSLNestedComponentRegistryRules#addDefaultNestedComponentRegistryRules}
     * method.
     */
    private DefaultNestedComponentRegistry createPopulatedRegistry() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        return registry;
    }

    /**
     * Verify that each host‑property‑component triple is registered correctly.
     * The {@code findDefaultComponentType} method is the only public way to
     * observe the internal mapping of {@link DefaultNestedComponentRegistry}.
     */
    @Test
    public void shouldRegisterAllExpectedMappings() {
        DefaultNestedComponentRegistry registry = createPopulatedRegistry();

        assertThat(registry.findDefaultComponentType(SSLComponent.class, "ssl"),
                sameInstance((Class<?>) SSLConfiguration.class));

        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "parameters"),
                sameInstance((Class<?>) SSLParametersConfiguration.class));

        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "keyStore"),
                sameInstance((Class<?>) KeyStoreFactoryBean.class));

        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "trustStore"),
                sameInstance((Class<?>) KeyStoreFactoryBean.class));

        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"),
                sameInstance((Class<?>) KeyManagerFactoryFactoryBean.class));

        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"),
                sameInstance((Class<?>) TrustManagerFactoryFactoryBean.class));

        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom"),
                sameInstance((Class<?>) SecureRandomFactoryBean.class));
    }

    /**
     * The registry should return {@code null} for unknown host/property pairs.
     */
    @Test
    public void shouldReturnNullForUnknownMappings() {
        DefaultNestedComponentRegistry registry = createPopulatedRegistry();

        // Unknown property name
        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "nonExistingProperty"));

        // Unknown host class
        assertNull(registry.findDefaultComponentType(String.class, "ssl"));
    }

    /**
     * The {@code findDefaultComponentTypeByTag} method is unrelated to the
     * rules added by this class, but it must behave gracefully – returning
     * {@code null} for tags that were never registered.
     */
    @Test
    public void findDefaultComponentTypeByTagShouldReturnNullForUnregisteredTag() {
        DefaultNestedComponentRegistry registry = createPopulatedRegistry();

        assertNull(registry.findDefaultComponentTypeByTag("ssl"));
        assertNull(registry.findDefaultComponentTypeByTag("parameters"));
    }

    /**
     * Calling the rule‑adding method with a {@code null} registry should
     * result in a {@link NullPointerException}. The method itself does not
     * perform a null‑check, so the exception originates from the first
     * {@code registry.add(...)} invocation.
     */
    @Test
    public void shouldThrowNPEWhenRegistryIsNull() {
        try {
            SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    /**
     * Adding the same default rules twice must not corrupt the registry.
     * The second invocation should simply overwrite the existing entries
     * with identical values, leaving the observable behaviour unchanged.
     */
    @Test
    public void addingRulesTwiceShouldKeepSameMappings() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // second addition
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // Verify a couple of mappings – the full set is already covered in
        // {@link #shouldRegisterAllExpectedMappings()}.
        assertThat(registry.findDefaultComponentType(SSLComponent.class, "ssl"),
                sameInstance((Class<?>) SSLConfiguration.class));
        assertThat(registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom"),
                sameInstance((Class<?>) SecureRandomFactoryBean.class));
    }

    /**
     * The {@code duplicate} method of {@link DefaultNestedComponentRegistry}
     * should copy all previously registered mappings. This test confirms that
     * a duplicated registry behaves identically to the original after the
     * rules have been added.
     */
    @Test
    public void duplicateShouldCopyAllMappings() {
        DefaultNestedComponentRegistry original = createPopulatedRegistry();
        DefaultNestedComponentRegistry copy = new DefaultNestedComponentRegistry();
        copy.duplicate(original);

        // Spot‑check a few mappings to ensure they were copied.
        assertThat(copy.findDefaultComponentType(SSLComponent.class, "ssl"),
                sameInstance((Class<?>) SSLConfiguration.class));
        assertThat(copy.findDefaultComponentType(SSLConfiguration.class, "keyStore"),
                sameInstance((Class<?>) KeyStoreFactoryBean.class));
        assertThat(copy.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"),
                sameInstance((Class<?>) TrustManagerFactoryFactoryBean.class));
    }
}
