package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SSLContextFactoryBean#setTrustManagerFactory(TrustManagerFactoryFactoryBean)}.
 */
public class SSLContextFactoryBean_setTrustManagerFactory_11_SDTest {

    @Test
    public void testSetTrustManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock TrustManagerFactoryFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        TrustManagerFactoryFactoryBean mockTrustManagerFactory = Mockito.mock(TrustManagerFactoryFactoryBean.class);

        // Act: invoke the method under test
        sslContextFactoryBean.setTrustManagerFactory(mockTrustManagerFactory);

        // Assert: the private field 'trustManagerFactory' must now reference the mock instance
        Field trustManagerFactoryField = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
        trustManagerFactoryField.setAccessible(true);
        Object actualValue = trustManagerFactoryField.get(sslContextFactoryBean);

        assertSame("The trustManagerFactory field should be set to the supplied mock instance",
                mockTrustManagerFactory, actualValue);
    }
}
