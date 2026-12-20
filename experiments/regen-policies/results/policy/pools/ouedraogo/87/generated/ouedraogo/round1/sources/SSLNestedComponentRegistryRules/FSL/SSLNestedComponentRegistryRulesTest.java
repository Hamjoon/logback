package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;

public class SSLNestedComponentRegistryRulesTest {

    @Test
    public void testAddDefaultRulesCreatesExpectedMappings() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // invoke the method under test
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // verify each mapping
        assertSame(SSLComponent.class,
                registry.findDefaultComponentType(SSLComponent.class, "ssl"));
        assertSame(SSLParametersConfiguration.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "parameters"));
        assertSame(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyStore"));
        assertSame(KeyStoreFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustStore"));
        assertSame(KeyManagerFactoryFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"));
        assertSame(TrustManagerFactoryFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"));
        assertSame(SecureRandomFactoryBean.class,
                registry.findDefaultComponentType(SSLConfiguration.class, "secureRandom"));
    }

    @Test
    public void testDuplicateCopiesAllMappings() {
        // source registry with the default rules
        DefaultNestedComponentRegistry source = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(source);

        // destination registry that will receive a copy
        DefaultNestedComponentRegistry destination = new DefaultNestedComponentRegistry();
        destination.duplicate(source);

        // the destination must now contain the same mappings as the source
        assertSame(SSLComponent.class,
                destination.findDefaultComponentType(SSLComponent.class, "ssl"));
        assertSame(SSLParametersConfiguration.class,
                destination.findDefaultComponentType(SSLConfiguration.class, "parameters"));
        assertSame(KeyStoreFactoryBean.class,
                destination.findDefaultComponentType(SSLConfiguration.class, "keyStore"));
        assertSame(KeyStoreFactoryBean.class,
                destination.findDefaultComponentType(SSLConfiguration.class, "trustStore"));
        assertSame(KeyManagerFactoryFactoryBean.class,
                destination.findDefaultComponentType(SSLConfiguration.class, "keyManagerFactory"));
        assertSame(TrustManagerFactoryFactoryBean.class,
                destination.findDefaultComponentType(SSLConfiguration.class, "trustManagerFactory"));
        assertSame(SecureRandomFactoryBean.class,
                destination.findDefaultComponentType(SSLConfiguration.class, "secureRandom"));
    }

    @Test
    public void testAddDefaultRulesIsIdempotent() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // first invocation
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // capture the mapping for a representative entry
        Class<?> firstCall = registry.findDefaultComponentType(SSLConfiguration.class, "keyStore");

        // second invocation – should not change the existing mapping
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        Class<?> secondCall = registry.findDefaultComponentType(SSLConfiguration.class, "keyStore");

        assertSame(firstCall, secondCall);
    }

    @Test
    public void testFindDefaultComponentTypeReturnsNullForUnknownMapping() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // unknown host class
        assertNull(registry.findDefaultComponentType(String.class, "anyProperty"));
        // known host class but unknown property
        assertNull(registry.findDefaultComponentType(SSLConfiguration.class, "nonExistent"));
    }

    @Test(expected = NullPointerException.class)
    public void testAddDefaultRulesThrowsNPEWhenRegistryIsNull() {
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null);
    }
}
