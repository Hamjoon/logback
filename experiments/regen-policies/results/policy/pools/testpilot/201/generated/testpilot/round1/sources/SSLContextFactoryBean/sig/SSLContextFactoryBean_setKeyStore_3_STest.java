package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SSLContextFactoryBean#setKeyStore(KeyStoreFactoryBean)}.
 */
public class SSLContextFactoryBean_setKeyStore_3_STest {

    @Test
    public void testSetKeyStore() throws Exception {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockKeyStore = org.mockito.Mockito.mock(KeyStoreFactoryBean.class);

        // Act: invoke the method under test
        bean.setKeyStore(mockKeyStore);

        // Assert: the private field "keyStore" must now reference the mock instance
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        Object actual = keyStoreField.get(bean);
        assertSame("The keyStore field should be set to the supplied instance", mockKeyStore, actual);
    }
}
