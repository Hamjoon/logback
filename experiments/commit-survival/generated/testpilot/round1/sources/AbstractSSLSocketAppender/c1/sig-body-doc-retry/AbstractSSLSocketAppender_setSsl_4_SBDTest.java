package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSSLSocketAppender#setSsl(SSLConfiguration)}.
 */
public class AbstractSSLSocketAppender_setSsl_4_SBDTest {

    /**
     * Minimal concrete subclass that satisfies the abstract contract of
     * {@link AbstractSSLSocketAppender} and exposes the {@code ssl} field via
     * reflection for verification.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        private static final long serialVersionUID = 1L;

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the SSL configuration handling.
        }

        /**
         * {@link AbstractSocketAppender} (the superclass of
         * {@link AbstractSSLSocketAppender}) declares an abstract method
         * {@code getPST()}.  The concrete {@link SocketAppender} returns a
         * {@link PatternLayoutEncoder}, so we implement the method with the same
         * return type and simply return {@code null} – the encoder is irrelevant
         * for this test.
         */
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }

        /** Retrieve the private {@code ssl} field via reflection. */
        SSLConfiguration getSslConfiguration() {
            try {
                java.lang.reflect.Field f = AbstractSSLSocketAppender.class
                        .getDeclaredField("ssl");
                f.setAccessible(true);
                return (SSLConfiguration) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException("Unable to access ssl field", e);
            }
        }
    }

    @Test
    public void testSetSsl() {
        // Arrange: create the appender and a mock SSLConfiguration
        TestAppender appender = new TestAppender();
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);

        // Act: set the SSL configuration
        appender.setSsl(mockSslConfig);

        // Assert: the internal field must reference the same instance we passed
        assertSame("The SSL configuration should be stored unchanged",
                mockSslConfig, appender.getSslConfiguration());

        // Act again with a different mock to ensure the setter overwrites the previous value
        SSLConfiguration anotherMock = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(anotherMock);

        // Assert: the new configuration replaces the old one
        assertSame("The SSL configuration should be replaced by the new instance",
                anotherMock, appender.getSslConfiguration());

        // Finally, verify that setting null clears the field (allowed by the implementation)
        appender.setSsl(null);
        assertNull("Setting null should clear the SSL configuration", appender.getSslConfiguration());
    }
}
