package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setKeyStore(KeyStoreFactoryBean)}.
 *
 * The original test tried to verify a call to {@code KeyStoreFactoryBean#setContext(SSLContextFactoryBean)},
 * but {@code setContext} expects a {@link Context}, not an {@code SSLContextFactoryBean}.
 * This fixed version supplies a mock {@link Context}, injects it into the {@code SSLContextFactoryBean},
 * and then verifies that the same context is passed to the {@code KeyStoreFactoryBean}.
 */
public class SSLContextFactoryBean_setKeyStore_3_STest {

    @Test
    public void testSetKeyStore() throws Exception {
        // Arrange: create the bean under test, a mock Context and a mock KeyStoreFactoryBean
        SSLContextFactoryBean sslContextFactoryBean = new SSLContextFactoryBean();

        Context mockContext = Mockito.mock(Context.class);
        sslContextFactoryBean.setContext(mockContext);   // the bean now holds a context

        KeyStoreFactoryBean mockKeyStore = Mockito.mock(KeyStoreFactoryBean.class);

        // Act: invoke the method under test
        sslContextFactoryBean.setKeyStore(mockKeyStore);

        // Assert 1: the mock KeyStoreFactoryBean should have received a call to setContext
        // with the same Context that we injected into the SSLContextFactoryBean.
        Mockito.verify(mockKeyStore).setContext(mockContext);

        // Assert 2: the private field 'keyStore' should now reference the mock instance
        Field keyStoreField = SSLContextFactoryBean.class.getDeclaredField("keyStore");
        keyStoreField.setAccessible(true);
        Object actualKeyStore = keyStoreField.get(sslContextFactoryBean);
        assertSame("The keyStore field should be set to the supplied mock", mockKeyStore, actualKeyStore);
    }
}
