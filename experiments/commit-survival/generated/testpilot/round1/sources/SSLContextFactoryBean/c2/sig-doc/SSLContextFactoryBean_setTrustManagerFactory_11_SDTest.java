package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link SSLContextFactoryBean#setTrustManagerFactory(TrustManagerFactoryFactoryBean)}.
 */
public class SSLContextFactoryBean_setTrustManagerFactory_11_SDTest {

    @Test
    public void testSetTrustManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock TrustManagerFactoryFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        TrustManagerFactoryFactoryBean mockTrustMgrFactory = org.mockito.Mockito.mock(TrustManagerFactoryFactoryBean.class);

        // Act: invoke the setter
        sslContextFactoryBean.setTrustManagerFactory(mockTrustMgrFactory);

        // Assert: the private field 'trustManagerFactory' should now reference the mock instance.
        // Use reflection because the field is package‑private / private in the production code.
        Field field = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
        field.setAccessible(true);
        Object actual = field.get(sslContextFactoryBean);

        assertSame("The trustManagerFactory field should be set to the supplied mock instance",
                mockTrustMgrFactory, actual);
    }
}
