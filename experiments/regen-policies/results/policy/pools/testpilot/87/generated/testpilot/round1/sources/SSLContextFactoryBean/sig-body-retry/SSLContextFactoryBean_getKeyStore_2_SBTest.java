package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBean_getKeyStore_2_SBTest {

    /**
     * Verifies that {@link SSLContextFactoryBean#getKeyStore()} returns the
     * {@link KeyStoreFactoryBean} instance that is already stored in the
     * private {@code keyStore} field.
     */
    @Test
    public void testGetKeyStoreWhenAlreadySet() throws Exception {
        // Arrange – create a mock KeyStoreFactoryBean
        KeyStoreFactoryBean mockKeyStoreFactoryBean = Mockito.mock(KeyStoreFactoryBean.class);

        // Create a real bean instance (no spying needed)
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Inject the mock into the private 'keyStore' field via reflection
        Field ksField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        ksField.setAccessible(true);
        ksField.set(bean, mockKeyStoreFactoryBean);

        // Act – invoke the method under test
        KeyStoreFactoryBean result = bean.getKeyStore();

        // Assert – the result should be the same mock instance we injected
        assertThat(result, is(sameInstance(mockKeyStoreFactoryBean)));
    }

    /**
     * Verifies the behaviour when the internal {@code keyStore} field is {@code null}.
     * In this situation {@code getKeyStore()} should attempt to obtain a keystore
     * from system properties. Because the test does not set those properties,
     * the expected result is {@code null}.
     */
    @Test
    public void testGetKeyStoreWhenNotSet() throws Exception {
        // Arrange – a fresh bean with a null 'keyStore' field
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Ensure the private field is indeed null (defensive)
        Field ksField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        ksField.setAccessible(true);
        ksField.set(bean, null);

        // Act
        KeyStoreFactoryBean result = bean.getKeyStore();

        // Assert – without system properties the method returns null
        assertThat(result, is(nullValue()));
    }
}
