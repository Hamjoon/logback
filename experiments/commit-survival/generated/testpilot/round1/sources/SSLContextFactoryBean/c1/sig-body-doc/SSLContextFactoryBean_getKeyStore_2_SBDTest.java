package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyStore()}.
 */
public class SSLContextFactoryBean_getKeyStore_2_SBDTest {

    @Test
    public void testGetKeyStore() {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockKeyStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: inject the mock via the public setter and retrieve it
        bean.setKeyStore(mockKeyStore);
        KeyStoreFactoryBean result = bean.getKeyStore();

        // Assert: the returned instance must be the same mock we set
        assertSame("getKeyStore() should return the previously set KeyStoreFactoryBean",
                mockKeyStore, result);
    }
}
