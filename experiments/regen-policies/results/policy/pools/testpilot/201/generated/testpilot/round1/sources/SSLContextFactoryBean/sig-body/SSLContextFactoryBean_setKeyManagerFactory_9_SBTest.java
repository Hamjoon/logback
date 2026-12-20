package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_setKeyManagerFactory_9_SBTest {

    @Test
    public void testSetKeyManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock KeyManagerFactoryFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyManagerFactoryFactoryBean mockKeyManagerFactory = Mockito.mock(KeyManagerFactoryFactoryBean.class);

        // Act: set the mock into the bean
        sslContextFactoryBean.setKeyManagerFactory(mockKeyManagerFactory);

        // Assert: the private field 'keyManagerFactory' should now reference the mock instance
        Field field = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        field.setAccessible(true);
        Object storedValue = field.get(sslContextFactoryBean);
        assertSame("The keyManagerFactory field should be set to the provided instance", mockKeyManagerFactory, storedValue);

        // Act again: set the field to null
        sslContextFactoryBean.setKeyManagerFactory(null);

        // Assert: the field should now be null
        Object nullValue = field.get(sslContextFactoryBean);
        assertNull("The keyManagerFactory field should be null after setting null", nullValue);
    }
}
