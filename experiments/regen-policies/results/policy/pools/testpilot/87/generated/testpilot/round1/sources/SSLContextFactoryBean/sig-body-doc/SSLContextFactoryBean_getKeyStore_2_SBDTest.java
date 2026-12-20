package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyStore()}.
 */
public class SSLContextFactoryBean_getKeyStore_2_SBDTest {

    @Test
    public void testGetKeyStore() {
        // Create a spy so we can stub the protected helper method.
        SSLContextFactoryBean bean = Mockito.spy(new SSLContextFactoryBean());

        // Mock the KeyStoreFactoryBean that the factory method should return.
        KeyStoreFactoryBean mockKeyStoreFactoryBean = Mockito.mock(KeyStoreFactoryBean.class);

        // Stub the protected method that creates the KeyStoreFactoryBean.
        // The real implementation looks at system properties; we bypass that.
        Mockito.doReturn(mockKeyStoreFactoryBean)
               .when(bean)
               .keyStoreFromSystemProperties(Mockito.anyString());

        // First call – should invoke the stubbed method and cache the result.
        KeyStoreFactoryBean firstCall = bean.getKeyStore();
        assertSame("First call should return the stubbed KeyStoreFactoryBean", 
                   mockKeyStoreFactoryBean, firstCall);

        // Second call – should return the cached instance without invoking the helper again.
        KeyStoreFactoryBean secondCall = bean.getKeyStore();
        assertSame("Second call should return the same cached KeyStoreFactoryBean", 
                   mockKeyStoreFactoryBean, secondCall);

        // Verify that the protected helper was called exactly once.
        Mockito.verify(bean, Mockito.times(1))
               .keyStoreFromSystemProperties(Mockito.anyString());
    }
}
