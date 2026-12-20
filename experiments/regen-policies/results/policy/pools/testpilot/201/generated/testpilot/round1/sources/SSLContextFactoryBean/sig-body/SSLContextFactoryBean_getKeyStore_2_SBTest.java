package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class SSLContextFactoryBean_getKeyStore_2_SBTest {

    @Test
    public void testGetKeyStore() throws Exception {
        // Create a real instance and spy on it so we can stub the protected helper method.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        SSLContextFactoryBean spyBean = Mockito.spy(bean);

        // Mock the KeyStoreFactoryBean that should be returned by the helper method.
        KeyStoreFactoryBean mockedKeyStore = mock(KeyStoreFactoryBean.class);

        // Stub the protected method keyStoreFromSystemProperties to return our mock.
        // The method is protected, so we use doReturn(...).when(...).
        doReturn(mockedKeyStore).when(spyBean).keyStoreFromSystemProperties(anyString());

        // First call – should trigger lazy initialization.
        KeyStoreFactoryBean firstResult = spyBean.getKeyStore();
        assertThat(firstResult, is(sameInstance(mockedKeyStore)));

        // Verify that the helper method was invoked exactly once with the expected constant.
        verify(spyBean, times(1)).keyStoreFromSystemProperties(eq(SSLContextFactoryBean.JSSE_KEY_STORE_PROPERTY));

        // Second call – should return the cached instance without invoking the helper again.
        KeyStoreFactoryBean secondResult = spyBean.getKeyStore();
        assertThat(secondResult, is(sameInstance(mockedKeyStore)));

        // Ensure no additional invocations occurred.
        verifyNoMoreInteractions(spyBean);
    }
}
