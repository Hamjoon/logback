package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBean_getTrustStore_4_SBDTest {

    @Test
    public void testGetTrustStore() throws Exception {
        // Arrange – create a spy of the bean and a mock KeyStoreFactoryBean
        SSLContextFactoryBean bean = Mockito.spy(new SSLContextFactoryBean());
        KeyStoreFactoryBean mockTrustStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Stub the protected method that creates a KeyStoreFactoryBean from system properties
        Mockito.doReturn(mockTrustStore)
               .when(bean)
               .keyStoreFromSystemProperties(Mockito.anyString());

        // Act – first call should trigger the stubbed method
        KeyStoreFactoryBean firstCall = bean.getTrustStore();

        // Assert – the returned object is the mock we supplied
        assertThat(firstCall, is(sameInstance(mockTrustStore)));

        // Act – second call should return the cached instance without invoking the stub again
        KeyStoreFactoryBean secondCall = bean.getTrustStore();

        // Assert – both calls return the same instance
        assertThat(secondCall, is(sameInstance(mockTrustStore)));

        // Verify that the protected helper was invoked exactly once
        Mockito.verify(bean, Mockito.times(1))
               .keyStoreFromSystemProperties(Mockito.anyString());
    }
}
