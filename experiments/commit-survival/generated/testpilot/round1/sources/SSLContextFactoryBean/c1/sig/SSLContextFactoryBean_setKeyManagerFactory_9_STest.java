package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.assertSame;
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
        KeyManagerFactoryFactoryBean mockKeyManagerFactory = Mockito.mock(KeyManagerFactoryFactoryBean.class);

        // Act: invoke the setter
        sslContextFactoryBean.setKeyManagerFactory(mockKeyManagerFactory);

        // Assert: the private field 'keyManagerFactory' now holds the mock instance
        Field field = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        field.setAccessible(true);
        Object actual = field.get(sslContextFactoryBean);
        assertSame("The keyManagerFactory field should reference the mock instance set via the setter",
                mockKeyManagerFactory, actual);
    }
}
