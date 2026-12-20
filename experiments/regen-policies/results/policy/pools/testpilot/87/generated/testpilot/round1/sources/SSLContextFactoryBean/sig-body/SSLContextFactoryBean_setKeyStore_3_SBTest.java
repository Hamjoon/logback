package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#setKeyStore(KeyStoreFactoryBean)}.
 */
public class SSLContextFactoryBean_setKeyStore_3_SBTest {

    @Test
    public void testSetKeyStore() throws Exception {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockKeyStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: set the key store
        sslContextFactoryBean.setKeyStore(mockKeyStore);

        // Assert: the private field 'keyStore' now references the mock instance
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        Object actual = keyStoreField.get(sslContextFactoryBean);
        assertSame("The keyStore field should be set to the provided instance", mockKeyStore, actual);

        // Act: set the key store to null
        sslContextFactoryBean.setKeyStore(null);

        // Assert: the private field should now be null
        Object afterNull = keyStoreField.get(sslContextFactoryBean);
        assertNull("The keyStore field should be null after setting null", afterNull);
    }
}
