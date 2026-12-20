package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setKeyStore(KeyStoreFactoryBean)}.
 */
public class SSLContextFactoryBean_setKeyStore_3_STest {

    @Test
    public void testSetKeyStore() throws Exception {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockKeyStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: invoke the method under test
        sslContextFactoryBean.setKeyStore(mockKeyStore);

        // Assert 1: the mock should have received a call to setContext with the SSLContextFactoryBean
        Mockito.verify(mockKeyStore).setContext(sslContextFactoryBean);

        // Assert 2: the private field 'keyStore' should now reference the mock instance
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        Object actualKeyStore = keyStoreField.get(sslContextFactoryBean);
        assertSame("The keyStore field should be set to the supplied mock", mockKeyStore, actualKeyStore);
    }
}
