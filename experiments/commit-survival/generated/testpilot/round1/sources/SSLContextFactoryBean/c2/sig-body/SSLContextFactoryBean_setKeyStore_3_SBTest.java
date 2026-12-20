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
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockKeyStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: set the mock key store on the bean
        bean.setKeyStore(mockKeyStore);

        // Assert: the private field 'keyStore' now references the mock we passed
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        Object actual = keyStoreField.get(bean);
        assertSame("The keyStore field should be set to the provided instance", mockKeyStore, actual);
    }
}
