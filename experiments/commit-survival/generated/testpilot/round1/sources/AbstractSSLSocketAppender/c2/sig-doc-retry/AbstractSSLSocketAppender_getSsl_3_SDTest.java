package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSsl()}.
 */
public class AbstractSSLSocketAppender_getSsl_3_SDTest {

    /**
     * Verifies that {@code getSsl()} returns a non‑null default configuration
     * when none has been set and that it returns the exact instance that was
     * supplied via {@code setSsl(SSLConfiguration)}.
     */
    @Test
    public void testGetSsl() {
        // Create a minimal concrete implementation of the abstract class.
        DummyAppender appender = new DummyAppender();

        // 1. No SSL configuration has been set yet – a default instance must be returned.
        SSLConfiguration defaultConfig = appender.getSsl();
        assertNotNull("Default SSL configuration should not be null", defaultConfig);

        // 2. Set a custom configuration and verify that the same instance is returned.
        SSLConfiguration customConfig = new SSLConfiguration();
        appender.setSsl(customConfig);

        SSLConfiguration retrieved = appender.getSsl();
        assertSame("getSsl() should return the configuration that was set", customConfig, retrieved);
    }

    /**
     * Minimal concrete subclass required to instantiate {@link AbstractSSLSocketAppender}.
     * Only the abstract contract is satisfied; the implementation does nothing.
     */
    private static class DummyAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        // AbstractSocketAppender defines an abstract getPST() method.
        // For the purpose of this test we can safely return null.
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }
    }
}
