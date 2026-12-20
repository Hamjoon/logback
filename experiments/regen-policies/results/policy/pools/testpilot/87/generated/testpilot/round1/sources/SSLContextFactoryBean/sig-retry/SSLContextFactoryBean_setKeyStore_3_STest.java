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

        // Assert: verify that the bean stored the exact instance we passed.
        // First try to use a public getter (if it exists). If the getter is absent,
        // fall back to reading the private field via reflection.
        try {
            // Look for a public getter named "getKeyStore"
            java.lang.reflect.Method getter = SSLContextFactoryBean.class.getMethod("getKeyStore");
            Object returned = getter.invoke(sslContextFactoryBean);
            assertThat("Returned key store should be the mock instance",
                       returned, is(sameInstance(mockKeyStoreFactoryBean)));
        } catch (NoSuchMethodException e) {
            // No public getter – use reflection to read the private field.
            try {
                java.lang.reflect.Field field = SSLContextFactoryBean.class.getDeclaredField("keyStore");
                field.setAccessible(true);
                Object fieldValue = field.get(sslContextFactoryBean);
                assertThat("Private field 'keyStore' should contain the mock instance",
                           fieldValue, is(sameInstance(mockKeyStoreFactoryBean)));
            } catch (Exception reflectionEx) {
                fail("Unable to verify that setKeyStore stored the provided KeyStoreFactoryBean: "
                     + reflectionEx);
            }
        } catch (Exception unexpected) {
            // Any other reflection‑related exception (IllegalAccessException, InvocationTargetException, …)
            fail("Unexpected exception while invoking getKeyStore(): " + unexpected);
        }
    }
}
