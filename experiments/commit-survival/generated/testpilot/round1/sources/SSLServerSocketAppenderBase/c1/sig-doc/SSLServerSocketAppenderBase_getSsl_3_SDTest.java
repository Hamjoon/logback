package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getSsl_3_SDTest {

    @Test
    public void testGetSsl() {
        // Create a minimal concrete instance of the abstract class
        SSLServerSocketAppenderBase<Object> appender = new SSLServerSocketAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // 1. When no SSL configuration has been set, getSsl() should return a non‑null default instance
        SSLConfiguration defaultConfig = appender.getSsl();
        assertNotNull("Default SSL configuration should not be null", defaultConfig);

        // Subsequent calls should return the same default instance (lazy‑initialised)
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent calls must return the same default instance", defaultConfig, secondCall);

        // 2. After explicitly setting an SSL configuration, getSsl() must return that exact instance
        SSLConfiguration customConfig = new SSLConfiguration();
        customConfig.setKeyStore("myTestKeystore"); // set a distinctive property
        appender.setSsl(customConfig);

        SSLConfiguration retrieved = appender.getSsl();
        assertSame("Custom SSL configuration should be returned after being set", customConfig, retrieved);
        assertEquals("The keyStore property must be preserved", "myTestKeystore", retrieved.getKeyStore());
    }
}
