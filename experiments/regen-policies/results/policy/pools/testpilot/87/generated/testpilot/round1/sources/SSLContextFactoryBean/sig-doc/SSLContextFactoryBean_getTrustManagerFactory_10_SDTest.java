package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustManagerFactory()}.
 */
public class SSLContextFactoryBean_getTrustManagerFactory_10_SDTest {

    @Test
    public void testGetTrustManagerFactory() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // The bean may need a ContextAware for internal logging – provide a mock if required.
        // If the method does not use it, the mock is harmless.
        ContextAware mockContext = Mockito.mock(ContextAware.class);
        bean.setContextAware(mockContext);

        // 1. When no TrustManagerFactoryFactoryBean has been set, a default instance must be returned.
        SSLContextFactoryBean.TrustManagerFactoryFactoryBean defaultFactory = bean.getTrustManagerFactory();
        assertNotNull("Default TrustManagerFactoryFactoryBean should not be null", defaultFactory);
        // The default should be an instance of the inner factory bean class.
        assertThat(defaultFactory, instanceOf(SSLContextFactoryBean.TrustManagerFactoryFactoryBean.class));

        // 2. When a custom TrustManagerFactoryFactoryBean is supplied, the same instance must be returned.
        @SuppressWarnings("unchecked")
        SSLContextFactoryBean.TrustManagerFactoryFactoryBean customFactory =
                (SSLContextFactoryBean.TrustManagerFactoryFactoryBean) Mockito.mock(
                        SSLContextFactoryBean.TrustManagerFactoryFactoryBean.class);
        bean.setTrustManagerFactory(customFactory);

        SSLContextFactoryBean.TrustManagerFactoryFactoryBean retrievedFactory = bean.getTrustManagerFactory();
        assertSame("The bean should return the custom TrustManagerFactoryFactoryBean that was set",
                customFactory, retrievedFactory);
    }
}
