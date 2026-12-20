package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import javax.net.ssl.TrustManagerFactory;

/**
 * Tests for {@link SSLContextFactoryBean#getTrustManagerFactory()}.
 */
public class SSLContextFactoryBean_getTrustManagerFactory_10_SDTest {

    @Test
    public void testGetTrustManagerFactory() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // The bean may need a Context for internal logging – provide a mock if required.
        // If the method does not use it, the mock is harmless.
        Context mockContext = Mockito.mock(Context.class);
        bean.setContext(mockContext);

        // 1. When no TrustManagerFactory has been set, a default instance must be returned.
        TrustManagerFactory defaultFactory = bean.getTrustManagerFactory();
        assertNotNull("Default TrustManagerFactory should not be null", defaultFactory);
        // The default should be an instance of javax.net.ssl.TrustManagerFactory (or a subclass).
        assertThat(defaultFactory, instanceOf(TrustManagerFactory.class));

        // 2. When a custom TrustManagerFactory is supplied, the same instance must be returned.
        TrustManagerFactory customFactory = Mockito.mock(TrustManagerFactory.class);
        bean.setTrustManagerFactory(customFactory);

        TrustManagerFactory retrievedFactory = bean.getTrustManagerFactory();
        assertSame("The bean should return the custom TrustManagerFactory that was set",
                customFactory, retrievedFactory);
    }
}
