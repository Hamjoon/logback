package ch.qos.logback.core.net;

import ch.qos.logback.core.encoder.PatternLayoutEncoderBase;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSsl_3_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing the {@code getSsl()} method.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test
        }

        @Override
        public void start() {
            // No‑op – not needed for this test
        }

        @Override
        public void stop() {
            // No‑op – not needed for this test
        }

        /**
         * {@link AbstractSocketAppender} (the superclass of {@link AbstractSSLSocketAppender})
         * declares an abstract {@code getPST()} method.  For the purpose of this test we
         * can safely return {@code null} because the method is never invoked.
         */
        @Override
        protected PatternLayoutEncoderBase<Object> getPST() {
            return null;
        }
    }

    @Test
    public void testGetSsl() {
        // Create the appender instance
        TestAppender appender = new TestAppender();

        // 1. When no SSL configuration has been set, getSsl() must return a non‑null default instance
        SSLConfiguration defaultConfig = appender.getSsl();
        assertNotNull("Default SSL configuration should not be null", defaultConfig);

        // 2. Set a custom SSLConfiguration and verify that getSsl() returns the same instance
        SSLConfiguration customConfig = new SSLConfiguration();
        // No additional configuration is required for the purpose of this test
        appender.setSsl(customConfig);

        SSLConfiguration retrievedConfig = appender.getSsl();
        assertSame("getSsl() should return the custom configuration that was set",
                customConfig, retrievedConfig);
    }
}
