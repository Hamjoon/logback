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
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        TrustManagerFactoryFactoryBean mockFactoryBean = Mockito.mock(TrustManagerFactoryFactoryBean.class);

        // Act: set the trust manager factory on the SSLContextFactoryBean
        sslContextFactoryBean.setTrustManagerFactory(mockFactoryBean);

        // Assert: the private field that holds the reference must now point to the mock
        // The field name in the actual Logback source is "trustManagerFactory".
        Field field = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
        field.setAccessible(true);
        Object fieldValue = field.get(sslContextFactoryBean);

        assertSame("The trust manager factory should be stored exactly as supplied",
                mockFactoryBean, fieldValue);
    }
}
