package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.InOrder;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class SSLNestedComponentRegistryRules_addDefaultNestedComponentRegistryRules_1_SBTest {

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange: create a mock registry
        DefaultNestedComponentRegistry registry = mock(DefaultNestedComponentRegistry.class);

        // Act: invoke the method under test
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // Assert: verify that the expected add calls were made in the correct order
        InOrder inOrder = inOrder(registry);
        inOrder.verify(registry).add(SSLComponent.class, "ssl", SSLConfiguration.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);

        // Ensure no other interactions occurred
        verifyNoMoreInteractions(registry);
    }
}
