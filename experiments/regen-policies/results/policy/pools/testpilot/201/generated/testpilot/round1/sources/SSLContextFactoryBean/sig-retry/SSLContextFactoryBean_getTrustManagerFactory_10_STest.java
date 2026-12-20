package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustManagerFactory()}.
 */
public class SSLContextFactoryBean_getTrustManagerFactory_10_STest {

    @Test
    public void testGetTrustManagerFactory() {
        // Arrange: create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // By default the trust manager factory should be a non‑null instance
        // (the implementation creates a default TrustManagerFactoryFactoryBean).
        assertNotNull("Expected default trustManagerFactory to be non‑null", bean.getTrustManagerFactory());
        assertTrue("Default trustManagerFactory should be of type TrustManagerFactoryFactoryBean",
                bean.getTrustManagerFactory() instanceof TrustManagerFactoryFactoryBean);

        // Create a mock TrustManagerFactoryFactoryBean
        TrustManagerFactoryFactoryBean mockTmfb = Mockito.mock(TrustManagerFactoryFactoryBean.class);

        // Act: set the mock on the bean
        bean.setTrustManagerFactory(mockTmfb);

        // Assert: the getter should return the same instance that was set
        assertSame("Getter should return the instance that was set via setter",
                mockTmfb, bean.getTrustManagerFactory());
    }
}
