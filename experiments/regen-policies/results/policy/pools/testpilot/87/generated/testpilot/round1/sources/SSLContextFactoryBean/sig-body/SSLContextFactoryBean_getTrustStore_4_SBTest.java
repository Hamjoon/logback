package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SSLContextFactoryBean_getTrustStore_4_SBTest {

    @Test
    public void testGetTrustStore() {
        // Create a spy of the bean so we can stub the protected helper method
        SSLContextFactoryBean bean = Mockito.spy(new SSLContextFactoryBean());

        // Mock the KeyStoreFactoryBean that the factory should return
        KeyStoreFactoryBean mockStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Stub the protected keyStoreFromSystemProperties method to return our mock
        Mockito.doReturn(mockStore).when(bean).keyStoreFromSystemProperties(Mockito.anyString());

        // First call – trustStore is null, so the stubbed method should be invoked
        KeyStoreFactoryBean first = bean.getTrustStore();
        assertSame("First call should return the mocked store", mockStore, first);

        // Second call – trustStore should be cached, no further invocation of the helper
        KeyStoreFactoryBean second = bean.getTrustStore();
        assertSame("Second call should return the same cached store", mockStore, second);

        // Verify that the helper method was called exactly once
        Mockito.verify(bean, Mockito.times(1)).keyStoreFromSystemProperties(Mockito.anyString());
    }
}
