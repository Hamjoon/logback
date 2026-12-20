package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class SSLContextFactoryBean_setKeyManagerFactory_9_STest {

    @Test
    public void testSetKeyManagerFactory() throws Exception {
        // Arrange: create the bean under test and a mock KeyManagerFactoryFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyManagerFactoryFactoryBean mockKeyManagerFactory = Mockito.mock(KeyManagerFactoryFactoryBean.class);

        // Act: set the mock into the SSLContextFactoryBean
        sslContextFactoryBean.setKeyManagerFactory(mockKeyManagerFactory);

        // Assert: the private field 'keyManagerFactory' should now reference the mock instance
        Field field = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        field.setAccessible(true);
        Object actual = field.get(sslContextFactoryBean);
        assertSame("The keyManagerFactory field should be set to the provided mock instance",
                mockKeyManagerFactory, actual);
    }
}
