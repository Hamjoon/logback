package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ServerSocketFactory;

/**
 * Tests for {@link SSLServerSocketAppenderBase#setSsl(SSLConfiguration)}.
 */
public class SSLServerSocketAppenderBase_setSsl_4_SBDTest {

    /**
     * Minimal concrete implementation of the abstract {@link SSLServerSocketAppenderBase}
     * so that we can instantiate it for testing.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {
        @Override
        public void start() {
            // No‑op for this test
        }

        @Override
        public void stop() {
            // No‑op for this test
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for this test
        }

        /**
         * The abstract {@code getPST()} method from {@link AbstractServerSocketAppender}
         * is not needed for this test, so we simply return {@code null}.
         */
        @Override
        protected ServerSocketFactory getPST() {
            return null;
        }
    }

    @Test
    public void testSetSsl() {
        // Arrange: create a mock SSLConfiguration and the test appender
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);
        TestAppender appender = new TestAppender();

        // Act: set the SSL configuration
        appender.setSsl(mockSsl);

        // Assert: the getter should return the same instance that was set
        assertSame(
                "The SSL configuration returned by getSsl() should be the same instance that was set",
                mockSsl,
                appender.getSsl()
        );
    }
}
