package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLContextFactoryBean_getTrustStore_4_SBTest {

    @Test
    public void testGetTrustStoreCaching() throws Exception {
        // Create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Mock the KeyStoreFactoryBean that we want the bean to return
        KeyStoreFactoryBean mockStore = org.mockito.Mockito.mock(KeyStoreFactoryBean.class);

        // Inject the mock into the private 'trustStore' field via reflection
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        trustStoreField.set(bean, mockStore);

        // First call – should return the injected mock
        KeyStoreFactoryBean first = bean.getTrustStore();
        assertSame("First call should return the injected mock store", mockStore, first);

        // Second call – should return the same cached instance
        KeyStoreFactoryBean second = bean.getTrustStore();
        assertSame("Second call should return the same cached store", mockStore, second);
    }
}
