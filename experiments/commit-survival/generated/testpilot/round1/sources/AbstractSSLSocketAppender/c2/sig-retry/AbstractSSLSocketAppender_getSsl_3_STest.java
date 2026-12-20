package ch.qos.logback.core.net;

import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSsl()}.
 */
public class AbstractSSLSocketAppender_getSsl_3_STest {

    /**
     * Verifies that {@code getSsl()} returns the SSL configuration that was
     * previously set via {@code setSsl(SSLConfiguration)} and that it is
     * {@code null} before any configuration is supplied.
     */
    @Test
    public void testGetSsl() {
        // Create a concrete instance of the abstract class.
        TestAppender appender = new TestAppender();

        // By default no SSL configuration is set.
        assertNull("SSL configuration should be null before being set", appender.getSsl());

        // Create a mock SSLConfiguration.
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);

        // Set the mock configuration.
        appender.setSsl(mockSsl);

        // The getter must now return the same instance that was set.
        assertSame("getSsl() should return the SSLConfiguration that was set", mockSsl, appender.getSsl());
    }

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing. The generic type parameter is {@code Object}
     * because the abstract class does not depend on the event type for the
     * {@code getSsl()} method.
     *
     * The {@code getPST()} method is required by {@link AbstractSocketAppender}
     * (the superclass of {@link AbstractSSLSocketAppender}). For the purpose
     * of this test it can safely return {@code null}.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for this test.
        }

        @Override
        public void start() {
            // No‑op for this test.
        }

        @Override
        public void stop() {
            // No‑op for this test.
        }

        /**
         * Required abstract method from {@link AbstractSocketAppender}.
         * The concrete implementation is irrelevant for the SSL tests, so we
         * simply return {@code null}.
         */
        @Override
        public PatternLayoutEncoder getPST() {
            return null;
        }
    }
}
