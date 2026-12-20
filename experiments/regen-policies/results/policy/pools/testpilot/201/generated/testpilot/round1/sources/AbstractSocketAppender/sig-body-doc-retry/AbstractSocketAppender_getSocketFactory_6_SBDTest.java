package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import javax.net.SocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * that exposes the protected {@code getSocketFactory()} method for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        // --------------------------------------------------------------------
        // Required abstract methods from AbstractSocketAppender
        // --------------------------------------------------------------------
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        /**
         * The original {@code AbstractSocketAppender} defines an abstract
         * {@code getPST()} method (used internally for protocol‑specific
         * handling).  For the purpose of this test the value is irrelevant,
         * so we simply return {@code null}.
         */
        @Override
        public String getPST() {
            return null;
        }

        // --------------------------------------------------------------------
        // Helper to expose the protected method under test
        // --------------------------------------------------------------------
        public SocketFactory exposeGetSocketFactory() {
            return super.getSocketFactory();
        }

        // --------------------------------------------------------------------
        // No‑op lifecycle methods – the base implementation is sufficient.
        // --------------------------------------------------------------------
        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    @Test
    public void testGetSocketFactory() {
        TestSocketAppender appender = new TestSocketAppender();

        // Invoke the method under test.
        SocketFactory socketFactory = appender.exposeGetSocketFactory();

        // Verify that a non‑null factory is returned and that it is the platform default.
        assertNotNull("SocketFactory should not be null", socketFactory);
        assertSame("SocketFactory should be the default instance",
                SocketFactory.getDefault(),
                socketFactory);
    }
}
