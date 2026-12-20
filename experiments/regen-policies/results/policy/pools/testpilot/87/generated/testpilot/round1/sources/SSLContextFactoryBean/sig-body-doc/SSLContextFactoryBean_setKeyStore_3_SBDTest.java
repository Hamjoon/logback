package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class SSLContextFactoryBean_setKeyStore_3_SBDTest {

    @Test
    public void testSetKeyStore() throws Exception {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockKeyStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: set the mock key store
        bean.setKeyStore(mockKeyStore);

        // Assert: the private field "keyStore" now holds the mock instance
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        Object stored = keyStoreField.get(bean);
        assertSame("The keyStore field should reference the mock instance", mockKeyStore, stored);

        // Act: set the key store to null
        bean.setKeyStore(null);

        // Assert: the field is cleared
        assertNull("The keyStore field should be null after setting null", keyStoreField.get(bean));
    }
}
