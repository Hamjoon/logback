package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest(SSLContextFactoryBean.class)
public class SSLContextFactoryBean_getKeyStore_2_SBTest {

    @Test
    public void testGetKeyStore() throws Exception {
        // Arrange: create a mock KeyStoreFactoryBean that will be returned by the private helper
        KeyStoreFactoryBean mockKeyStore = mock(KeyStoreFactoryBean.class);

        // Create a real SSLContextFactoryBean and spy on it so we can stub the private method
        SSLContextFactoryBean bean = PowerMockito.spy(new SSLContextFactoryBean());

        // Stub the private method keyStoreFromSystemProperties to return our mock
        PowerMockito.doReturn(mockKeyStore)
                .when(bean, "keyStoreFromSystemProperties", anyString());

        // Act: first call – should trigger lazy initialization
        KeyStoreFactoryBean firstCallResult = bean.getKeyStore();

        // Assert: the result should be the mock we supplied
        assertThat(firstCallResult, is(sameInstance(mockKeyStore)));

        // Act: second call – should return the already‑initialized instance without invoking the helper again
        KeyStoreFactoryBean secondCallResult = bean.getKeyStore();

        // Assert: both calls return the same instance
        assertThat(secondCallResult, is(sameInstance(mockKeyStore)));

        // Verify that the private helper was invoked exactly once
        PowerMockito.verifyPrivate(bean, times(1))
                .invoke("keyStoreFromSystemProperties", anyString());
    }
}
