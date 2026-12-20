package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#setKeyStore(KeyStoreFactoryBean)}.
 */
public class SSLContextFactoryBean_setKeyStore_3_SBDTest {

    @Test
    public void testSetKeyStore() {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockKeyStoreFactoryBean = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: set the mock key store on the SSLContextFactoryBean
        sslContextFactoryBean.setKeyStore(mockKeyStoreFactoryBean);

        // Assert: the internal keyStore reference should be the same mock instance
        assertSame("The keyStore should be set to the provided instance",
                mockKeyStoreFactoryBean,
                sslContextFactoryBean.getKeyStore());
    }
}
