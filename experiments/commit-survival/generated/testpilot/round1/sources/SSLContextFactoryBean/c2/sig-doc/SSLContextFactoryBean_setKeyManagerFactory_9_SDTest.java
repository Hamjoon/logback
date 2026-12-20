package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_setKeyManagerFactory_9_SDTest {

    @Test
    public void testSetKeyManagerFactory() throws Exception {
        // Arrange
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyManagerFactoryFactoryBean mockKeyMgrFactory = Mockito.mock(KeyManagerFactoryFactoryBean.class);

        // Act – set a non‑null factory
        sslContextFactoryBean.setKeyManagerFactory(mockKeyMgrFactory);

        // Assert – the private field must contain the same instance we passed
        Field field = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        field.setAccessible(true);
        Object stored = field.get(sslContextFactoryBean);
        assertSame("The keyManagerFactory field should reference the mock instance", mockKeyMgrFactory, stored);

        // Act – set a null factory
        sslContextFactoryBean.setKeyManagerFactory(null);

        // Assert – the field should now be null
        Object storedAfterNull = field.get(sslContextFactoryBean);
        assertNull("The keyManagerFactory field should be null after setting null", storedAfterNull);
    }
}
