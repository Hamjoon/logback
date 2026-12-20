package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertNull;

/**
 * Tests for {@link SSLContextFactoryBean#setKeyStore(KeyStoreFactoryBean)}.
 */
public class SSLContextFactoryBean_setKeyStore_3_SBDTest {

    @Test
    public void testSetKeyStore() throws Exception {
        // Arrange
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockKeyStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act – set a non‑null key store
        sslContextFactoryBean.setKeyStore(mockKeyStore);

        // Assert – the private field should contain the same instance
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        Object storedValue = keyStoreField.get(sslContextFactoryBean);
        assertSame("The keyStore field should reference the mock instance set via setKeyStore",
                mockKeyStore, storedValue);

        // Act – set a null key store
        sslContextFactoryBean.setKeyStore(null);

        // Assert – the private field should now be null
        Object nullValue = keyStoreField.get(sslContextFactoryBean);
        assertNull("The keyStore field should be null after setting null", nullValue);
    }
}
