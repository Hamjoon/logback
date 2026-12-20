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
public class SSLContextFactoryBean_setTrustManagerFactory_11_STest {

    @Test
    public void testSetTrustManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock TrustManagerFactoryFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        TrustManagerFactoryFactoryBean mockFactory = Mockito.mock(TrustManagerFactoryFactoryBean.class);

        // Act: set the mock factory
        bean.setTrustManagerFactory(mockFactory);

        // Assert: the private field 'trustManagerFactory' should now reference the mock
        Field trustMgrField = SSLContextFactoryBean.class.getDeclaredField("trustManagerFactory");
        trustMgrField.setAccessible(true);
        Object fieldValue = trustMgrField.get(bean);
        assertSame("trustManagerFactory should be set to the provided mock instance", mockFactory, fieldValue);

        // Act: set the property to null
        bean.setTrustManagerFactory(null);

        // Assert: the field should now be null
        Object fieldValueAfterNull = trustMgrField.get(bean);
        assertNull("trustManagerFactory should be null after setting null", fieldValueAfterNull);
    }
}
