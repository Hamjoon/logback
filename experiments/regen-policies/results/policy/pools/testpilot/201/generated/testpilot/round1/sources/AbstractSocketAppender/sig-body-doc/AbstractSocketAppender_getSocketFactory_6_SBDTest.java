package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import java.net.SocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * that exposes the protected {@code getSocketFactory()} method for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        // AbstractSocketAppender requires concrete implementations of these methods.
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        // Expose the protected method so the test can call it.
        public SocketFactory exposeGetSocketFactory() {
            return super.getSocketFactory();
        }

        // The remaining abstract methods (if any) are given trivial implementations.
        @Override
        public void start() {
            // No‑op for this test.
            super.start();
        }

        @Override
        public void stop() {
            // No‑op for this test.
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
