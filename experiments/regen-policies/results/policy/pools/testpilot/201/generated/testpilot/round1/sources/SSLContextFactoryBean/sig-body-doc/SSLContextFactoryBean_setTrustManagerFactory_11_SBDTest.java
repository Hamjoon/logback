package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setTrustManagerFactory(TrustManagerFactoryFactoryBean)}.
 */
public class SSLContextFactoryBean_setTrustManagerFactory_11_SBDTest {

    @Test
    public void testSetTrustManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock TrustManagerFactoryFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        TrustManagerFactoryFactoryBean mockFactory = Mockito.mock(TrustManagerFactoryFactoryBean.class);

        // Act: set the mock factory
        bean.setTrustManagerFactory(mockFactory);

        // Assert: the private field "trustManagerFactory" must now reference the mock
        Field trustMgrField = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
        trustMgrField.setAccessible(true);
        Object fieldValue = trustMgrField.get(bean);
        assertSame("trustManagerFactory should be set to the supplied instance", mockFactory, fieldValue);

        // Act: set the factory to null
        bean.setTrustManagerFactory(null);

        // Assert: the field should be cleared
        assertNull("trustManagerFactory should be null after setting null", trustMgrField.get(bean));
    }
}
