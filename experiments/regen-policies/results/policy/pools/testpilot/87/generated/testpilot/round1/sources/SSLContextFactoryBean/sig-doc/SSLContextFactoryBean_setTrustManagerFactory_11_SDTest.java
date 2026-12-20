package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#setTrustManagerFactory(TrustManagerFactoryFactoryBean)}.
 */
public class SSLContextFactoryBean_setTrustManagerFactory_11_SDTest {

    @Test
    public void testSetTrustManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock TrustManagerFactoryFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        TrustManagerFactoryFactoryBean mockFactory = Mockito.mock(TrustManagerFactoryFactoryBean.class);

        // Act: set the trust manager factory
        bean.setTrustManagerFactory(mockFactory);

        // Assert: the private field "trustManagerFactory" now holds the mock instance
        Field field = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
        field.setAccessible(true);
        Object stored = field.get(bean);
        assertSame("The trustManagerFactory field should reference the object passed to the setter",
                mockFactory, stored);

        // Act again: set the trust manager factory to null
        bean.setTrustManagerFactory(null);

        // Assert: the field should now be null
        Object cleared = field.get(bean);
        assertNull("The trustManagerFactory field should be null after setting null", cleared);
    }
}
