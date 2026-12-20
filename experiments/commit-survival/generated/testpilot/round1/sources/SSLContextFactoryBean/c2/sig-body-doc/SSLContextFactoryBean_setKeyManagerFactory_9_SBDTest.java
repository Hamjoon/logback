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
public class SSLContextFactoryBean_setKeyManagerFactory_9_SBDTest {

    @Test
    public void testSetKeyManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock KeyManagerFactoryFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyManagerFactoryFactoryBean mockKeyMgrFactory = Mockito.mock(KeyManagerFactoryFactoryBean.class);

        // Act: set the mock into the SSLContextFactoryBean
        sslContextFactoryBean.setKeyManagerFactory(mockKeyMgrFactory);

        // Assert: the private field 'keyManagerFactory' now references the mock instance
        Field field = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        field.setAccessible(true);
        Object actual = field.get(sslContextFactoryBean);
        assertSame("The keyManagerFactory field should reference the mock instance set via setter",
                mockKeyMgrFactory, actual);

        // Additional check: setting null should clear the field
        sslContextFactoryBean.setKeyManagerFactory(null);
        Object afterNull = field.get(sslContextFactoryBean);
        assertNull("The keyManagerFactory field should be null after setting null", afterNull);
    }
}
