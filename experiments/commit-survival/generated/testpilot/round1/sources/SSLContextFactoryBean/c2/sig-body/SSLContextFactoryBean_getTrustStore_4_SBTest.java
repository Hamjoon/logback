package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests the lazy‑initialisation behaviour of {@link SSLContextFactoryBean#getTrustStore()}.
 * The method should obtain a {@link KeyStoreFactoryBean} from system properties the first
 * time it is called and then cache the result for subsequent calls.
 */
public class SSLContextFactoryBean_getTrustStore_4_SBTest {

    @Test
    public void testGetTrustStore() {
        // Arrange: create a spy so we can stub the protected helper method
        SSLContextFactoryBean bean = Mockito.spy(new SSLContextFactoryBean());

        // Mock the KeyStoreFactoryBean that the helper method will return
        KeyStoreFactoryBean mockStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Stub the protected keyStoreFromSystemProperties(...) method
        Mockito.doReturn(mockStore)
               .when(bean)
               .keyStoreFromSystemProperties(SSLContextFactoryBean.JSSE_TRUST_STORE_PROPERTY);

        // Act: first invocation – should trigger the helper method
        KeyStoreFactoryBean firstResult = bean.getTrustStore();

        // Assert: the returned object is the mocked store
        assertSame("First call should return the mocked KeyStoreFactoryBean", mockStore, firstResult);

        // Verify that the helper method was called exactly once with the correct property name
        Mockito.verify(bean, Mockito.times(1))
               .keyStoreFromSystemProperties(SSLContextFactoryBean.JSSE_TRUST_STORE_PROPERTY);

        // Act: second invocation – should return the cached instance without calling the helper again
        KeyStoreFactoryBean secondResult = bean.getTrustStore();

        // Assert: the same instance is returned
        assertSame("Second call should return the same cached KeyStoreFactoryBean", mockStore, secondResult);

        // Verify that no additional calls to the helper method were made
        Mockito.verify(bean, Mockito.times(1))
               .keyStoreFromSystemProperties(Mockito.anyString());
    }
}
