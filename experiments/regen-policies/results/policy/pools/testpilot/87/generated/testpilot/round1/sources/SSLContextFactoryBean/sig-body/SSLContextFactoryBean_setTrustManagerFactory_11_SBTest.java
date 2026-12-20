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
public class SSLContextFactoryBean_setTrustManagerFactory_11_SBTest {

    @Test
    public void testSetTrustManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock TrustManagerFactoryFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        TrustManagerFactoryFactoryBean mockTrustMgrFactory = Mockito.mock(TrustManagerFactoryFactoryBean.class);

        // Act: invoke the setter
        sslContextFactoryBean.setTrustManagerFactory(mockTrustMgrFactory);

        // Assert: the private field "trustManagerFactory" now holds the mock instance
        Field field = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
        field.setAccessible(true);
        Object actual = field.get(sslContextFactoryBean);
        assertSame("The trustManagerFactory field should reference the object passed to the setter",
                mockTrustMgrFactory, actual);
    }
}
