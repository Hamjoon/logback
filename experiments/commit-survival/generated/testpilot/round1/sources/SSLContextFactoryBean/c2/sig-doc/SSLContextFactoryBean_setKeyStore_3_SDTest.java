package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class SSLContextFactoryBean_setKeyStore_3_SDTest {

    @Test
    public void testSetKeyStore() throws Exception {
        // Arrange: create the factory bean and a mock KeyStoreFactoryBean
        SSLContextFactoryBean factoryBean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockKeyStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: set the mock key store on the factory bean
        factoryBean.setKeyStore(mockKeyStore);

        // Assert: the private 'keyStore' field of SSLContextFactoryBean should now hold the mock
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        Object actual = keyStoreField.get(factoryBean);
        assertSame("SSLContextFactoryBean#setKeyStore should store the supplied KeyStoreFactoryBean",
                mockKeyStore, actual);
    }
}
