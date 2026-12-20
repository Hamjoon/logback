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
public class SSLContextFactoryBean_setKeyStore_3_SDTest {

    @Test
    public void testSetKeyStore() throws Exception {
        // Arrange
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockKeyStoreFactoryBean = Mockito.mock(KeyStoreFactoryBean.class);

        // Act – set a non‑null KeyStoreFactoryBean
        sslContextFactoryBean.setKeyStore(mockKeyStoreFactoryBean);

        // Assert – the private field "keyStore" should now reference the mock instance
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        Object storedValue = keyStoreField.get(sslContextFactoryBean);
        assertSame("The keyStore field should contain the instance passed to setKeyStore",
                mockKeyStoreFactoryBean, storedValue);

        // Act – set a null KeyStoreFactoryBean (clearing the reference)
        sslContextFactoryBean.setKeyStore(null);

        // Assert – the private field should now be null
        Object clearedValue = keyStoreField.get(sslContextFactoryBean);
        assertNull("The keyStore field should be null after setting a null value", clearedValue);
    }
}
