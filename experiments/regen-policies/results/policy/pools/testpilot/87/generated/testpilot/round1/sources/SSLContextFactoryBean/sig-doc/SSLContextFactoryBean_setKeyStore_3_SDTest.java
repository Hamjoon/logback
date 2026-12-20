package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setKeyStore(KeyStoreFactoryBean)}.
 */
public class SSLContextFactoryBean_setKeyStore_3_SDTest {

    @Test
    public void testSetKeyStore() throws Exception {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockKeyStoreFactoryBean = org.mockito.Mockito.mock(KeyStoreFactoryBean.class);

        // Act: invoke the setter
        sslContextFactoryBean.setKeyStore(mockKeyStoreFactoryBean);

        // Assert: the private field "keyStore" must now reference the mock instance
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        Object actual = keyStoreField.get(sslContextFactoryBean);
        assertSame("The keyStore field should be set to the supplied KeyStoreFactoryBean",
                mockKeyStoreFactoryBean, actual);
    }
}
