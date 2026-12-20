package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSSLSocketAppender#setSsl(SSLConfiguration)}.
 */
public class AbstractSSLSocketAppender_setSsl_4_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * so that we can instantiate it for testing.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }

        /**
         * {@link AbstractSocketAppender} (the superclass of {@link AbstractSSLSocketAppender})
         * declares an abstract {@code getPST()} method.  For the purpose of this test we can
         * return {@code null} because the method is not used by {@code setSsl()}.
         */
        @Override
        protected String getPST() {
            return null;
        }
    }

    @Test
    public void testSetSsl() throws Exception {
        TestAppender appender = new TestAppender();

        // Access the private 'ssl' field via reflection
        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);

        // Initially the field should be null
        assertNull("SSL field should start as null", sslField.get(appender));

        // Set a mock SSLConfiguration and verify the field is updated
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(mockSsl);
        assertSame("SSL field should contain the instance passed to setSsl", mockSsl, sslField.get(appender));

        // Setting null should clear the field
        appender.setSsl(null);
        assertNull("SSL field should be null after setting null", sslField.get(appender));
    }
}
