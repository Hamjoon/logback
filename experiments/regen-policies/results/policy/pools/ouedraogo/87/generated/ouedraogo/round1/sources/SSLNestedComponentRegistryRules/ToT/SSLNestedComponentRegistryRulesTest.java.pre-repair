package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SSLNestedComponentRegistryRules}.
 *
 * <p>The suite is written from the perspective of three “experts”.  
 * Each expert contributed one test case covering a distinct aspect
 * (standard behaviour, registry duplication, and error handling).  
 * Together they provide full coverage of the only public method
 * {@code addDefaultNestedComponentRegistryRules}.</p>
 */
public class SSLNestedComponentRegistryRulesTest {

    /**
     * Expert 1 – verifies that the static method registers *all* expected
     * host‑property‑component triples.  The assertions use
     * {@link DefaultNestedComponentRegistry#findDefaultComponentType(Class, String)}
     * which is the public lookup API provided by the registry.
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRules_registersAllMappings() {
        // given
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // when
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // then – each mapping defined in the source class must be present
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
     * Expert 2 – checks that the registry can be duplicated correctly.
     * The {@code duplicate} method should copy *all* mappings from a source
     * registry into a fresh instance.
     */
    @Test
    public void testDuplicateCopiesAllMappings() {
        // given – a registry populated by the rules
        DefaultNestedComponentRegistry source = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(source);

        // when – a second registry duplicates the first one
        DefaultNestedComponentRegistry copy = new DefaultNestedComponentRegistry();
        copy.duplicate(source);

        // then – every mapping must be identical in the copy
        assertEquals(source.findDefaultComponentType(SSLComponent.class, "ssl"),
                copy.findDefaultComponentType(SSLComponent.class, "ssl"));

        assertEquals(source.findDefaultComponentType(SSLConfiguration.class, "parameters"),
                copy.findDefaultComponentType(SSLConfiguration.class, "parameters"));

        assertEquals(source.findDefaultComponentType(SSLConfiguration.class, "keyStore"),
                copy.findDefaultComponentType(SSLConfiguration.class, "keyStore"));

        assertEquals(source.findDefaultComponentType(SSLConfiguration.class, "trustStore"),
                copy.findDefaultComponentType(SSLConfiguration.class, "trustStore"));

        assertEquals(source.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"),
                copy.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"));

        assertEquals(source.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"),
                copy.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"));

        assertEquals(source.findDefaultComponentType(SSLConfiguration.class, "secureRandom"),
                copy.findDefaultComponentType(SSLConfiguration.class, "secureRandom"));
    }

    /**
     * Expert 3 – validates error handling.  Passing {@code null} as the
     * registry argument must result in a {@link NullPointerException}
     * because {@code DefaultNestedComponentRegistry#add(...)} cannot
     * operate on a null reference.
     */
    @Test(expected = NullPointerException.class)
    public void testAddDefaultNestedComponentRegistryRules_nullRegistry_throwsNPE() {
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
    }
}
