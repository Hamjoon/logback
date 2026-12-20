package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.io.OutputStream;

/**
 * Tests for {@link AbstractSSLSocketAppender#setSsl(SSLConfiguration)}.
 */
public class AbstractSSLSocketAppender_setSsl_4_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * so that we can instantiate it for testing.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the SSL setter.
        }

        @Override
        public void start() {
            // No‑op.
        }

        @Override
        public void stop() {
            // No‑op.
        }

        /**
         * {@link AbstractSSLSocketAppender} inherits the abstract method
         * {@code getPST()} from {@link AbstractSocketAppender}.  For the purpose
         * of this test the method can simply return {@code null} because the
         * socket‑related functionality is never exercised.
         */
        @Override
        protected OutputStream getPST() {
            return null;
        }
    }

    @Test
    public void testSetSsl() throws Exception {
        // Arrange: create a mock SSLConfiguration and the appender under test.
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);
        TestAppender appender = new TestAppender();

        // Act: invoke the method under test.
        appender.setSsl(mockSsl);

        // Assert: the private field "ssl" must now reference the mock we passed.
        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Object actual = sslField.get(appender);
        assertSame("The ssl field should be set to the provided configuration", mockSsl, actual);
    }
}
