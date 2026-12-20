package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SSLContextFactoryBean_setKeyManagerFactory_9_SDTest {

    @Test
    public void testSetKeyManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock context
        SSLContextFactoryBean sslBean = new SSLContextFactoryBean();
        Context mockContext = mock(Context.class);
        sslBean.setContext(mockContext);

        // Arrange: create a mock KeyManagerFactoryFactoryBean
        KeyManagerFactoryFactoryBean mockKeyMgrFactory = mock(KeyManagerFactoryFactoryBean.class);

        // Act: invoke the method under test
        sslBean.setKeyManagerFactory(mockKeyMgrFactory);

        // Assert: the key manager factory bean should receive the same context
        verify(mockKeyMgrFactory, times(1)).setContext(mockContext);

        // Assert: the internal field 'keyManagerFactory' must be set to the mock instance
        Field field = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        field.setAccessible(true);
        Object actual = field.get(sslBean);
        assertSame("The keyManagerFactory field should reference the supplied bean",
                mockKeyMgrFactory, actual);
    }
}
