package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyStore()}.
 */
public class SSLContextFactoryBean_getKeyStore_2_SBDTest {

    @Test
    public void testGetKeyStore() throws Exception {
        // Arrange: create a mock KeyStoreFactoryBean that will be returned by the protected helper.
        KeyStoreFactoryBean mockKeyStoreFactoryBean = Mockito.mock(KeyStoreFactoryBean.class);

        // Create a real instance and spy on it so we can stub the protected method.
        SSLContextFactoryBean bean = Mockito.spy(new SSLContextFactoryBean());

        // Stub the protected method keyStoreFromSystemProperties to return our mock.
        Mockito.doReturn(mockKeyStoreFactoryBean)
               .when(bean)
               .keyStoreFromSystemProperties(SSLContextFactoryBean.JSSE_KEY_STORE_PROPERTY);

        // Act: first call – should trigger the lazy initialization.
        KeyStoreFactoryBean firstResult = bean.getKeyStore();

        // Assert: the returned bean is the mock we supplied.
        assertThat(firstResult, is(sameInstance(mockKeyStoreFactoryBean)));

        // Verify that the helper method was invoked exactly once with the correct property name.
        Mockito.verify(bean, Mockito.times(1))
               .keyStoreFromSystemProperties(SSLContextFactoryBean.JSSE_KEY_STORE_PROPERTY);

        // Act: second call – should return the cached instance without invoking the helper again.
        KeyStoreFactoryBean secondResult = bean.getKeyStore();

        // Assert: both calls return the same instance.
        assertThat(secondResult, is(sameInstance(mockKeyStoreFactoryBean)));

        // Verify that the helper method was not called a second time.
        Mockito.verify(bean, Mockito.times(1))
               .keyStoreFromSystemProperties(SSLContextFactoryBean.JSSE_KEY_STORE_PROPERTY);
    }
}
