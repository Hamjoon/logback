package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSSLSocketAppender#setSsl(SSLConfiguration)}.
 */
public class AbstractSSLSocketAppender_setSsl_4_SBDTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code ssl} field via a getter.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        private static final long serialVersionUID = 1L;

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the SSL configuration handling.
        }

        /** Expose the protected {@code ssl} field for verification. */
        SSLConfiguration getSslConfiguration() {
            return this.ssl;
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
