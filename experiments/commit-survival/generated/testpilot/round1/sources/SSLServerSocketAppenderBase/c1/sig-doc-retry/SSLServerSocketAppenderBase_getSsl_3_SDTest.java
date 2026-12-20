package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getSsl_3_SDTest {

    @Test
    public void testGetSsl() {
        // Use the concrete implementation so we do not have to implement abstract members ourselves
        SSLServerSocketAppenderBase<Object> appender = new SSLServerSocketAppender<Object>();

        // 1. When no SSL configuration has been set, getSsl() should return a non‑null default instance
        SSLConfiguration defaultConfig = appender.getSsl();
        assertNotNull("Default SSL configuration should not be null", defaultConfig);

        // Subsequent calls should return the same default instance (lazy‑initialised)
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent calls must return the same default instance", defaultConfig, secondCall);

        // 2. After explicitly setting an SSL configuration, getSsl() must return that exact instance
        SSLConfiguration customConfig = new SSLConfiguration();

        // SSLConfiguration expects a KeyStoreFactoryBean, not a plain String
        KeyStoreFactoryBean ksfb = new KeyStoreFactoryBean();
        // No further configuration is required for the purpose of this test
        customConfig.setKeyStore(ksfb);

        // set a distinctive property that we can later verify
        customConfig.setKeyStorePassword("myTestPassword");
        appender.setSsl(customConfig);

        SSLConfiguration retrieved = appender.getSsl();
        assertSame("Custom SSL configuration should be returned after being set", customConfig, retrieved);
        assertEquals("The keyStorePassword property must be preserved",
                "myTestPassword", retrieved.getKeyStorePassword());
    }
}
