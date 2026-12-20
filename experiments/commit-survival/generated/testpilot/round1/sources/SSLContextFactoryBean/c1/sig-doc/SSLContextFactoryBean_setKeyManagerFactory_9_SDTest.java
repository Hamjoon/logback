package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SSLContextFactoryBean#setKeyManagerFactory(KeyManagerFactoryFactoryBean)}.
 */
public class SSLContextFactoryBean_setKeyManagerFactory_9_SDTest {

    @Test
    public void testSetKeyManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock KeyManagerFactoryFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyManagerFactoryFactoryBean mockKeyManagerFactory = Mockito.mock(KeyManagerFactoryFactoryBean.class);

        // Act: set the mock into the SSLContextFactoryBean
        sslContextFactoryBean.setKeyManagerFactory(mockKeyManagerFactory);

        // Assert: the internal field (or getter) now holds the same instance we passed in
        // Prefer a public getter if it exists; otherwise fall back to reflection.
        try {
            Method getter = SSLContextFactoryBean.class.getMethod("getKeyManagerFactory");
            Object actual = getter.invoke(sslContextFactoryBean);
            assertSame("Getter should return the same instance that was set", mockKeyManagerFactory, actual);
        } catch (NoSuchMethodException nsme) {
            // No public getter – access the private field directly
            Field field = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
            field.setAccessible(true);
            Object actual = field.get(sslContextFactoryBean);
            assertSame("Private field should contain the same instance that was set", mockKeyManagerFactory, actual);
        }
    }
}
