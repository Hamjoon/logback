package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBean_getTrustStore_4_SBDTest {

    @Test
    public void testGetTrustStore() throws Exception {
        // Arrange – create a bean and inject a mock trust store via reflection
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Use reflection to set the private 'trustStore' field
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        trustStoreField.set(bean, mockTrustStore);

        // Act – first call should return the injected mock
        KeyStoreFactoryBean firstCall = bean.getTrustStore();

        // Assert – the returned object is the mock we injected
        assertThat(firstCall, is(sameInstance(mockTrustStore)));

        // Act – second call should return the cached instance
        KeyStoreFactoryBean secondCall = bean.getTrustStore();

        // Assert – both calls return the same instance
        assertThat(secondCall, is(sameInstance(mockTrustStore)));
    }
}
