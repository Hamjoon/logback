package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class SSLNestedComponentRegistryRules_addDefaultNestedComponentRegistryRules_1_SBTest {

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange: create a mock registry
        DefaultNestedComponentRegistry registry = Mockito.mock(DefaultNestedComponentRegistry.class);

        // Act: invoke the method under test
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // Assert: verify that the expected registrations were added
        verify(registry).add(SSLComponent.class, "ssl", SSLConfiguration.class);
        verify(registry).add(SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        verify(registry).add(SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);

        // Ensure no other interactions occurred
        verifyNoMoreInteractions(registry);
    }
}
