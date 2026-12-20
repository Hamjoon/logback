package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link AbstractSocketAppender#connectionFailed(SocketConnector, Exception)}.
 */
public class AbstractSocketAppender_connectionFailed_4_STest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} that records the
     * arguments passed to {@code addError(String,Throwable)} so that they can be
     * asserted in the test.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        String capturedMessage;
        Throwable capturedThrowable;

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        public void start() {
            // No‑op – not needed for this test.
        }

        @Override
        public void stop() {
            // No‑op – not needed for this test.
        }

        /**
         * {@link AbstractSocketAppender} declares an abstract {@code getPST()}
         * method. For the purpose of this test we can simply return {@code null}.
         */
        @Override
        public PatternLayoutEncoder getPST() {
            return null;
        }

        /**
         * Capture the parameters for verification while still delegating to the
         * super implementation so that the status manager (if any) behaves as in
         * production code.
         */
        @Override
        public void addError(String msg, Throwable ex) {
            this.capturedMessage = msg;
            this.capturedThrowable = ex;
            super.addError(msg, ex);
        }
    }

    /**
     * Minimal concrete {@link SocketConnector} that supplies the host and port
     * required by {@link AbstractSocketAppender#connectionFailed(SocketConnector, Exception)}.
     */
    private static class TestSocketConnector extends SocketConnector {
        private final String host;
        private final int port;

        TestSocketConnector(String host, int port) {
            this.host = host;
            this.port = port;
        }

        @Override
        public String getRemoteHost() {
            return host;
        }

        @Override
        public int getPort() {
            return port;
        }
    }

    @Test
    public void testConnectionFailed() {
        // Arrange: create the appender and a test SocketConnector.
        TestAppender appender = new TestAppender();
        SocketConnector testConnector = new TestSocketConnector("testhost", 9999);

        RuntimeException cause = new RuntimeException("boom");

        // Act: invoke the method under test.
        appender.connectionFailed(testConnector, cause);

        // Assert: the appender should have recorded an error containing host/port
        // and the original exception.
        assertNotNull("Error message should have been captured", appender.capturedMessage);
        assertTrue("Message should contain the remote host",
                appender.capturedMessage.contains("testhost"));
        assertTrue("Message should contain the remote port",
                appender.capturedMessage.contains("9999"));
        assertSame("The captured throwable must be the original exception",
                cause, appender.capturedThrowable);
    }
}
