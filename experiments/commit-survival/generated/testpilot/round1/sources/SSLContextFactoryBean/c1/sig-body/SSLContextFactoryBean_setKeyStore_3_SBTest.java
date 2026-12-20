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
        // Arrange
        SSLContextFactoryBean sslFactory = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockKeyStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: set a non‑null key store
        sslFactory.setKeyStore(mockKeyStore);

        // Assert: the private field 'keyStore' now references the mock instance
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        Object storedValue = keyStoreField.get(sslFactory);
        assertSame("The keyStore field should contain the instance passed to setKeyStore",
                mockKeyStore, storedValue);

        // Act: set the key store to null
        sslFactory.setKeyStore(null);

        // Assert: the private field should now be null
        Object storedAfterNull = keyStoreField.get(sslFactory);
        assertNull("The keyStore field should be null after setting null", storedAfterNull);
    }
}
