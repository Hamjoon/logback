package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractSocketAppender_connectionFailed_4_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiation in the test.
     */
    static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "dummyHost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        protected void postProcess(java.net.Socket socket) throws java.io.IOException {
            // no‑op for the test
        }

        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }
    }

    @Test
    public void testConnectionFailed() {
        // Create a spy so we can verify the protected addError(...) call
        TestAppender appender = Mockito.spy(new TestAppender());

        // Mock a SocketConnector that returns predictable host/port values
        SocketConnector mockConnector = Mockito.mock(SocketConnector.class);
        when(mockConnector.getRemoteHost()).thenReturn("myhost");
        when(mockConnector.getPort()).thenReturn(9999);

        // The exception that will be passed to connectionFailed(...)
        RuntimeException cause = new RuntimeException("simulated failure");

        // Invoke the method under test
        appender.connectionFailed(mockConnector, cause);

        // Verify that addError(String, Throwable) was invoked with a message containing
        // the host and port supplied by the mocked connector and with the original exception.
        verify(appender, times(1)).addError(
                argThat(msg -> msg != null && msg.contains("myhost") && msg.contains("9999")),
                eq(cause));

        // The AbstractSocketAppender is expected to clear its internal connector reference
        // after a failure. Use reflection to inspect the private field.
        try {
            java.lang.reflect.Field connectorField = AbstractSocketAppender.class
                    .getDeclaredField("connector");
            connectorField.setAccessible(true);
            Object connectorValue = connectorField.get(appender);
            assertNull("Connector reference should be cleared after connection failure", connectorValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inspect connector field via reflection: " + e);
        }
    }
}
