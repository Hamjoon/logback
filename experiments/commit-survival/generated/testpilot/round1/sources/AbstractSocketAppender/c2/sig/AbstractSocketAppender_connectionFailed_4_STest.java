package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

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

        @Override
        protected void addError(String msg, Throwable ex) {
            // Capture the parameters for verification.
            this.capturedMessage = msg;
            this.capturedThrowable = ex;
            // Still delegate to the super implementation so that the status manager
            // (if any) behaves as in production code.
            super.addError(msg, ex);
        }
    }

    @Test
    public void testConnectionFailed() {
        // Arrange: create the appender and a mocked SocketConnector.
        TestAppender appender = new TestAppender();
        SocketConnector mockConnector = Mockito.mock(SocketConnector.class);
        Mockito.when(mockConnector.getRemoteHost()).thenReturn("testhost");
        Mockito.when(mockConnector.getPort()).thenReturn(9999);

        RuntimeException cause = new RuntimeException("boom");

        // Act: invoke the method under test.
        appender.connectionFailed(mockConnector, cause);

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
