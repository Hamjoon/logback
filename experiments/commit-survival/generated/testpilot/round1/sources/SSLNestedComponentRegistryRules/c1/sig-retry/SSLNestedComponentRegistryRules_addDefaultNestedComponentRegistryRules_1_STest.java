package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit test for {@link SSLNestedComponentRegistryRules#addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry)}.
 *
 * The method is expected to register a fixed set of nested‑component rules with the supplied
 * {@link DefaultNestedComponentRegistry}. By mocking the registry we can verify that the
 * correct element names and component classes are passed to {@code addComponent(...)}.
 */
public class SSLNestedComponentRegistryRules_addDefaultNestedComponentRegistryRules_1_STest {

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange: create a mock registry that records calls to addComponent(...)
        DefaultNestedComponentRegistry registry = Mockito.mock(DefaultNestedComponentRegistry.class);

        // Act: invoke the static method under test
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // Assert: verify that the expected rules have been added
        Mockito.verify(registry).addComponent("ssl", SSLConfiguration.class);
        Mockito.verify(registry).addComponent("keyStore", KeyStoreFactoryBean.class);
        Mockito.verify(registry).addComponent("trustStore", TrustStoreFactoryBean.class);
        Mockito.verify(registry).addComponent("keyManagerFactory", KeyManagerFactoryBean.class);
        Mockito.verify(registry).addComponent("trustManagerFactory", TrustManagerFactoryBean.class);

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(registry);
    }
}
