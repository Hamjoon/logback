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
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyManagerFactoryFactoryBean mockKeyMgrFactory = Mockito.mock(KeyManagerFactoryFactoryBean.class);

        // Act: invoke the setter
        sslContextFactoryBean.setKeyManagerFactory(mockKeyMgrFactory);

        // Assert: the private field "keyManagerFactory" must now reference the mock instance.
        // Use reflection because SSLContextFactoryBean does not expose a public getter.
        Field field = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        field.setAccessible(true);
        Object actual = field.get(sslContextFactoryBean);
        assertSame("The keyManagerFactory field should be set to the supplied mock instance",
                mockKeyMgrFactory, actual);
    }
}
