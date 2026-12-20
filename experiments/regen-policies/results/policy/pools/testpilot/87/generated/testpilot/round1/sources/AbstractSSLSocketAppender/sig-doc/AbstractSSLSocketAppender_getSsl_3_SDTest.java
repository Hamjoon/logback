package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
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
    }

    @Test
    public void testGetSsl() {
        // Create the appender instance
        TestAppender appender = new TestAppender();

        // 1. When no SSL configuration has been set, getSsl() must return a non‑null default instance
        SSLConfiguration defaultConfig = appender.getSsl();
        assertNotNull("Default SSL configuration should not be null", defaultConfig);

        // The default configuration should be a fresh instance (i.e., not the same as any custom one we will set later)
        // No further assertions on its internal state are required for this test.

        // 2. Set a custom SSLConfiguration and verify that getSsl() returns the same instance
        SSLConfiguration customConfig = new SSLConfiguration();
        // Optionally configure something to prove it is the exact object we supplied
        customConfig.setSslParametersConfiguration(new SSLParametersConfiguration());

        appender.setSsl(customConfig);

        SSLConfiguration retrievedConfig = appender.getSsl();
        assertSame("getSsl() should return the custom configuration that was set", customConfig, retrievedConfig);
    }
}
