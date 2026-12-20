package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link SSLContextFactoryBean#getKeyStore()}.
 *
 * The original test failed because {@link SSLContextFactoryBean} requires a
 * {@link Context} to be injected before it can lazily create a
 * {@link KeyStoreFactoryBean}. Without a context the bean returns {@code null}.
 *
 * This version supplies a mock {@link Context} so that the lazy‑initialisation
 * path is exercised and the returned {@link KeyStoreFactoryBean} is non‑null
 * and cached.
 */
public class SSLContextFactoryBean_getKeyStore_2_STest {

    @Test
    public void testGetKeyStore() {
        // Arrange: create the bean under test and inject a mock Context
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        Context mockContext = Mockito.mock(Context.class);
        bean.setContext(mockContext);   // required for lazy initialisation

        // Act: obtain the KeyStoreFactoryBean for the first time
        KeyStoreFactoryBean first = bean.getKeyStore();

        // Assert: the returned object must not be null
        assertNotNull("The first call to getKeyStore() should return a non‑null instance", first);

        // Act: obtain the KeyStoreFactoryBean a second time
        KeyStoreFactoryBean second = bean.getKeyStore();

        // Assert: subsequent calls must return the same instance (lazy‑initialisation, no recreation)
        assertSame("Repeated calls to getKeyStore() must return the same instance", first, second);
    }
}
