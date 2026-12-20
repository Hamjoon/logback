package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getSsl_3_STest {

    @Test
    public void testGetSsl() {
        // Create a concrete instance of the abstract SSLServerSocketAppenderBase
        SSLServerSocketAppenderBase<Object> appender = new SSLServerSocketAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // 1. Verify that a default SSLConfiguration is created when none is set
        SSLConfiguration defaultConfig = appender.getSsl();
        assertNotNull("Default SSLConfiguration should not be null", defaultConfig);

        // 2. Set a custom SSLConfiguration and verify that getSsl returns the same instance
        SSLConfiguration customConfig = new SSLConfiguration();
        customConfig.setKeyStore("testKeystore"); // distinguish the instance
        appender.setSsl(customConfig);

        SSLConfiguration retrievedConfig = appender.getSsl();
        assertSame("Retrieved SSLConfiguration should be the same instance that was set", customConfig, retrievedConfig);
        assertEquals("The retrieved configuration should retain the set property",
                "testKeystore", retrievedConfig.getKeyStore());
    }
}
