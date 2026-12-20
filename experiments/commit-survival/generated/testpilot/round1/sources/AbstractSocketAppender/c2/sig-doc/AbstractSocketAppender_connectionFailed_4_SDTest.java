package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSocketAppender_connectionFailed_4_SDTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} that records calls to
     * {@code startInternal()} and {@code addError(...)} so that we can assert the
     * behaviour of {@code connectionFailed(...)}.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        // flags / captured values for verification
        boolean startInternalCalled = false;
        String capturedErrorMessage = null;
        Throwable capturedErrorThrowable = null;

        // a no‑op encoder – required by the abstract base class
        private final EncoderBase<Object> encoder = new EncoderBase<Object>() {
            @Override
            public void doEncode(Object event) {
                // no‑op
            }

            @Override
            public void close() {
                // no‑op
            }

            @Override
            public void init(java.io.OutputStream os) {
                // no‑op
            }
        };

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 12345;
        }

        @Override
        public EncoderBase<Object> getEncoder() {
            return encoder;
        }

        @Override
        public void start() {
            // delegate to the super implementation so that startInternal() is invoked
            super.start();
        }

        @Override
        protected void startInternal() {
            // record that startInternal() was invoked – the real implementation would
            // create a new SocketConnector.
            startInternalCalled = true;
        }

        @Override
        protected void stopInternal() {
            // no‑op for the test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // capture the error details for later assertions
            capturedErrorMessage = msg;
            capturedErrorThrowable = ex;
        }

        // expose the protected connector field for the test via a setter
        void setConnector(SocketConnector connector) {
            this.connector = connector;
        }

        // expose the protected connector field for verification
        SocketConnector getConnector() {
            return this.connector;
        }
    }

    @Test
    public void testConnectionFailed() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // make reconnection delay zero so that the method does not sleep
        appender.setReconnectionDelay(new Duration(0));

        // create a dummy SocketConnector instance (inner class) and assign it
        // to the appender's protected field
        AbstractSocketAppender<Object>.SocketConnector dummyConnector =
                appender.new SocketConnector();
        appender.setConnector(dummyConnector);

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        RuntimeException failure = new RuntimeException("simulated failure");
        appender.connectionFailed(dummyConnector, failure);

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // 1. The connector reference must have been cleared.
        assertNull("Connector should be cleared after a failure", appender.getConnector());

        // 2. startInternal() must have been invoked to trigger a reconnection attempt.
        assertTrue("startInternal() should be called to reconnect", appender.startInternalCalled);

        // 3. An error must have been logged containing host, port and the original exception.
        assertNotNull("Error message should be recorded", appender.capturedErrorMessage);
        assertTrue("Error message should contain remote host",
                appender.capturedErrorMessage.contains(appender.getRemoteHost()));
        assertTrue("Error message should contain remote port",
                appender.capturedErrorMessage.contains(String.valueOf(appender.getPort())));
        assertSame("Captured throwable should be the original exception", failure, appender.capturedErrorThrowable);
    }
}
