package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_getKeyManagerFactory_8_SBDTest {

    @Test
    public void testGetKeyManagerFactory() throws Exception {
        // Create the bean under test
        SSLContextFactoryBean factoryBean = new SSLContextFactoryBean();

        // 1. When no KeyManagerFactoryFactoryBean has been set, a default instance must be returned
        KeyManagerFactoryFactoryBean defaultKmf = factoryBean.getKeyManagerFactory();
        assertNotNull("Default KeyManagerFactoryFactoryBean should not be null", defaultKmf);
        // The default instance should be a *new* object each call when the internal field is still null
        // (the implementation creates a new instance on each call). Verify that a second call also
        // returns a non‑null but *different* instance.
        KeyManagerFactoryFactoryBean secondDefaultKmf = factoryBean.getKeyManagerFactory();
        assertNotSame("Two default instances should be distinct objects", defaultKmf, secondDefaultKmf);

        // 2. When a custom KeyManagerFactoryFactoryBean is supplied, the same instance must be returned
        KeyManagerFactoryFactoryBean customKmf = new KeyManagerFactoryFactoryBean();
        // Use reflection to inject the custom instance (the setter is not part of the public API)
        Field field = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        field.setAccessible(true);
        field.set(factoryBean, customKmf);

        KeyManagerFactoryFactoryBean retrievedKmf = factoryBean.getKeyManagerFactory();
        assertSame("The custom KeyManagerFactoryFactoryBean should be returned unchanged", customKmf, retrievedKmf);
    }
}
