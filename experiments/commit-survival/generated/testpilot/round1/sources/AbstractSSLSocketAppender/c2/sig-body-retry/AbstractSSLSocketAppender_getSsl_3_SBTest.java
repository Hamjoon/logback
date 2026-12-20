package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSsl_3_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing the protected {@code getSsl()} method.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        /** Required abstract method – public in the superclass. */
        @Override
        public String getRemoteHost() {
            // Dummy host – not used in this test
            return "localhost";
        }

        /** Required abstract method – public in the superclass. */
        @Override
        public int getPort() {
            // Dummy port – not used in this test
            return 0;
        }

        /**
         * Required abstract method from {@link AbstractSocketAppender}.
         * The concrete value is irrelevant for this test, so we return {@code null}.
         */
        @Override
        public String getPST() {
            return null;
        }

        // The abstract class also defines a {@code start()} method that may be
        // called by the framework, but it is not needed for this unit test.
        // Providing a no‑op implementation satisfies the compiler.
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }
    }

    @Test
    public void testGetSsl() {
        TestAppender appender = new TestAppender();

        // First invocation should lazily create a new SSLConfiguration instance.
        SSLConfiguration first = appender.getSsl();
        assertNotNull("The first call to getSsl() must not return null", first);

        // Subsequent invocations must return the same instance (no re‑creation).
        SSLConfiguration second = appender.getSsl();
        assertSame("Subsequent calls to getSsl() must return the same instance", first, second);
    }
}
