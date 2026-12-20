package ch.qos.logback.core.net.ssl;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.net.ssl.SSLNestedComponentRegistryRules;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SSLNestedComponentRegistryRules_addDefaultNestedComponentRegistryRules_1_SBTest {

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange: create a mock registry
        DefaultNestedComponentRegistry mockRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);

        // Act: invoke the method under test
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(mockRegistry);

        // Assert: verify that the expected registrations were performed
        Mockito.verify(mockRegistry).add(SSLComponent.class, "ssl", SSLConfiguration.class);
        Mockito.verify(mockRegistry).add(SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        Mockito.verify(mockRegistry).add(SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        Mockito.verify(mockRegistry).add(SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        Mockito.verify(mockRegistry).add(SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        Mockito.verify(mockRegistry).add(SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        Mockito.verify(mockRegistry).add(SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);

        // Ensure no other interactions occurred
        Mockito.verifyNoMoreInteractions(mockRegistry);
    }
}
