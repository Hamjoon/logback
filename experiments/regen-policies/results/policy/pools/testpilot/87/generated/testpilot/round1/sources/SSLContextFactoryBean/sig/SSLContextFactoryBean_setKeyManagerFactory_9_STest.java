package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#setKeyManagerFactory(KeyManagerFactoryFactoryBean)}.
 */
public class SSLContextFactoryBean_setKeyManagerFactory_9_STest {

    @Test
    public void testSetKeyManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock KeyManagerFactoryFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        KeyManagerFactoryFactoryBean mockFactory = Mockito.mock(KeyManagerFactoryFactoryBean.class);

        // Use reflection to access the private field that stores the factory
        Field kmfField = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        kmfField.setAccessible(true);

        // Pre‑condition: the field should be null before any setter call
        assertNull("keyManagerFactory should be null before setter is invoked", kmfField.get(bean));

        // Act: set a non‑null factory
        bean.setKeyManagerFactory(mockFactory);

        // Assert: the private field now references the mock we supplied
        assertSame("keyManagerFactory should reference the supplied mock instance",
                mockFactory, kmfField.get(bean));

        // Act: set the factory to null
        bean.setKeyManagerFactory(null);

        // Assert: the field is cleared (null)
        assertNull("keyManagerFactory should be null after setting null", kmfField.get(bean));
    }
}
