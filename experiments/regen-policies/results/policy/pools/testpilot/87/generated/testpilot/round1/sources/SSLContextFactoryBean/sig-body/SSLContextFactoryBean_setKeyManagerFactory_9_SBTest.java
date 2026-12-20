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
public class SSLContextFactoryBean_setKeyManagerFactory_9_SBTest {

    @Test
    public void testSetKeyManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock KeyManagerFactoryFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        KeyManagerFactoryFactoryBean mockFactory = Mockito.mock(KeyManagerFactoryFactoryBean.class);

        // Act: set the mock factory
        bean.setKeyManagerFactory(mockFactory);

        // Assert: the private field 'keyManagerFactory' now holds the mock instance
        Field field = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        field.setAccessible(true);
        Object stored = field.get(bean);
        assertSame("The keyManagerFactory field should reference the mock instance set via the setter",
                mockFactory, stored);

        // Act again: set the field to null
        bean.setKeyManagerFactory(null);

        // Assert: the field is now null
        stored = field.get(bean);
        assertNull("The keyManagerFactory field should be null after setting null", stored);
    }
}
