package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#setKeyStore(KeyStoreFactoryBean)}.
 */
public class SSLContextFactoryBean_setKeyStore_3_STest {

    @Test
    public void testSetKeyStore() {
        // Arrange: create the bean under test and a mock KeyStoreFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();
        KeyStoreFactoryBean mockKeyStoreFactoryBean = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: set the mock key store on the SSLContextFactoryBean
        sslContextFactoryBean.setKeyStore(mockKeyStoreFactoryBean);

        // Assert: the key store reference inside the bean should be the same mock instance
        // The SSLContextFactoryBean exposes the key store via a getter (getKeyStore)
        // If the getter is not public, we fall back to reflection to verify the private field.
        try {
            // Prefer the public getter if it exists
            KeyStoreFactoryBean returned = sslContextFactoryBean.getKeyStore();
            assertThat("Returned key store should be the mock instance", returned, is(sameInstance(mockKeyStoreFactoryBean)));
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback: use reflection to read the private field named "keyStore"
            try {
                java.lang.reflect.Field field = SSLContextFactoryBean.class.getDeclaredField("keyStore");
                field.setAccessible(true);
                Object fieldValue = field.get(sslContextFactoryBean);
                assertThat("Private field 'keyStore' should contain the mock instance", fieldValue, is(sameInstance(mockKeyStoreFactoryBean)));
            } catch (Exception reflectionEx) {
                fail("Unable to verify that setKeyStore stored the provided KeyStoreFactoryBean: " + reflectionEx);
            }
        }
    }
}
