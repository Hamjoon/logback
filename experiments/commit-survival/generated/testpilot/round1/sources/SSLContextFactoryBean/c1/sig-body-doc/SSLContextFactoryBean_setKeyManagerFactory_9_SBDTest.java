package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setKeyManagerFactory(KeyManagerFactoryFactoryBean)}.
 */
public class SSLContextFactoryBean_setKeyManagerFactory_9_SBDTest {

    @Test
    public void testSetKeyManagerFactory() throws Exception {
        // Arrange: create the SSLContextFactoryBean and a mock KeyManagerFactoryFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyManagerFactoryFactoryBean mockKeyManagerFactory = Mockito.mock(KeyManagerFactoryFactoryBean.class);

        // Act: set the key manager factory on the SSLContextFactoryBean
        sslContextFactoryBean.setKeyManagerFactory(mockKeyManagerFactory);

        // Assert: the private field 'keyManagerFactory' now holds the mock instance
        Field field = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        field.setAccessible(true);
        Object actual = field.get(sslContextFactoryBean);
        assertSame("The keyManagerFactory field should reference the instance passed to the setter",
                mockKeyManagerFactory, actual);
    }
}
