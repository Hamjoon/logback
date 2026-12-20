package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.encoder.PatternLayoutEncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getSsl_3_STest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * required for the test. The abstract {@code getPST()} method is
     * implemented to return {@code null} because the test does not depend on
     * its behaviour.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op – we only need a concrete class for testing
        }

        @Override
        public PatternLayoutEncoderBase<Object> getPST() {
            // The concrete return type matches the abstract method signature.
            return null;
        }
    }

    @Test
    public void testGetSsl() {
        // Create a concrete instance of the abstract SSLServerSocketAppenderBase
        SSLServerSocketAppenderBase<Object> appender = new TestAppender();

        // 1. Verify that a default SSLConfiguration is created when none is set
        SSLConfiguration defaultConfig = appender.getSsl();
        assertNotNull("Default SSLConfiguration should not be null", defaultConfig);

        // 2. Set a custom SSLConfiguration and verify that getSsl returns the same instance
        SSLConfiguration customConfig = new SSLConfiguration();
        // No need to set any properties on the configuration for this test
        appender.setSsl(customConfig);

        SSLConfiguration retrievedConfig = appender.getSsl();
        assertSame(
                "Retrieved SSLConfiguration should be the same instance that was set",
                customConfig,
                retrievedConfig
        );
    }
}
