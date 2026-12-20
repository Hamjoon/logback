package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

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

            @Override
            public byte[] headerBytes() {
                return null;
            }

            @Override
            public byte[] footerBytes() {
                return null;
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
        public PreSerializationTransformer<Object> getPST() {
            // simple transformer that just returns the string representation as bytes
            return new PreSerializationTransformer<Object>() {
                @Override
                public byte[] transform(Object event) {
                    return event == null ? null : event.toString().getBytes();
                }
            };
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

        /** expose the protected {@code connectionFailed} method for the test */
        public void invokeConnectionFailed(Object connector, Throwable ex) {
            // the original method is protected, so we can call it directly here
            connectionFailed(connector, ex);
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

        // obtain the private inner class {@code SocketConnector}
        Class<?> socketConnectorClass = null;
        for (Class<?> c : AbstractSocketAppender.class.getDeclaredClasses()) {
            if ("SocketConnector".equals(c.getSimpleName())) {
                socketConnectorClass = c;
                break;
            }
        }
        assertNotNull("SocketConnector inner class not found", socketConnectorClass);

        // instantiate the connector (its constructor expects the outer instance)
        Constructor<?> ctor = socketConnectorClass.getDeclaredConstructor(AbstractSocketAppender.class);
        ctor.setAccessible(true);
        Object dummyConnector = ctor.newInstance(appender);

        // inject the dummy connector into the appender (field is private)
        Field connectorField = AbstractSocketAppender.class.getDeclaredField("connector");
        connectorField.setAccessible(true);
        connectorField.set(appender, dummyConnector);

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        RuntimeException failure = new RuntimeException("simulated failure");
        appender.invokeConnectionFailed(dummyConnector, failure);

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // 1. The connector reference must have been cleared.
        Object afterConnector = connectorField.get(appender);
        assertNull("Connector should be cleared after a failure", afterConnector);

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
