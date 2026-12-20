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
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        TrustManagerFactoryFactoryBean mockFactory = Mockito.mock(TrustManagerFactoryFactoryBean.class);

        // Act: invoke the setter
        bean.setTrustManagerFactory(mockFactory);

        // Assert: the private field 'trustManagerFactory' now holds the mock instance
        Field field = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
        field.setAccessible(true);
        Object actual = field.get(bean);
        assertSame("The trustManagerFactory field should reference the mock instance set via the setter",
                mockFactory, actual);
    }
}
