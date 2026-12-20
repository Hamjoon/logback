package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSsl_3_STest {

    // Minimal concrete implementation of the abstract class
    private static class DummyAppender extends AbstractSSLSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testGetSsl() {
        DummyAppender appender = new DummyAppender();

        // 1. Verify the default SSLConfiguration is non‑null
        SSLConfiguration defaultConfig = appender.getSsl();
        assertNotNull("Default SSLConfiguration should not be null", defaultConfig);

        // 2. Set a custom SSLConfiguration and verify that getSsl returns the same instance
        SSLConfiguration customConfig = new SSLConfiguration();
        customConfig.setKeyStore("myKeystore");
        appender.setSsl(customConfig);

        SSLConfiguration retrievedConfig = appender.getSsl();
        assertSame("getSsl should return the instance set via setSsl", customConfig, retrievedConfig);
        assertEquals("The keyStore property should be preserved", "myKeystore", retrievedConfig.getKeyStore());
    }
}
