package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBean_getKeyStore_2_SBTest {

    @Test
    public void testGetKeyStore() throws Exception {
        // Arrange – create a mock KeyStoreFactoryBean that will be returned by the protected helper
        KeyStoreFactoryBean mockKeyStoreFactoryBean = Mockito.mock(KeyStoreFactoryBean.class);

        // Create a spy of the bean under test so we can stub the protected method
        SSLContextFactoryBean bean = Mockito.spy(new SSLContextFactoryBean());

        // Stub the protected method keyStoreFromSystemProperties to return our mock
        Mockito.doReturn(mockKeyStoreFactoryBean)
               .when(bean)
               .keyStoreFromSystemProperties(Mockito.anyString());

        // Ensure the internal keyStore field is null (it is by default, but we reset it just in case)
        java.lang.reflect.Field ksField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        ksField.setAccessible(true);
        ksField.set(bean, null);

        // Act – invoke the method under test
        KeyStoreFactoryBean result = bean.getKeyStore();

        // Assert – the result should be the mock we supplied
        assertThat(result, is(sameInstance(mockKeyStoreFactoryBean)));

        // Verify that the protected helper was called exactly once with the expected constant
        Mockito.verify(bean, Mockito.times(1))
               .keyStoreFromSystemProperties(SSLContextFactoryBean.JSSE_KEY_STORE_PROPERTY);
    }
}
