package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Fixed test for {@link AbstractSocketAppender#connectionFailed(SocketConnector, Throwable)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@link AbstractSocketAppender} declares the abstract method {@code getPST()},
 *       which was not implemented in the test concrete subclass.</li>
 *   <li>The inner class {@code SocketConnector} was referenced without its
 *       enclosing class, causing compilation errors.</li>
 *   <li>The test tried to stub non‑existent methods on the wrong type.</li>
 * </ul>
 *
 * <p>This version implements the missing abstract method, references the correct
 * inner class, and stubs the required getter methods on a mock of that inner
 * class. The rest of the test logic remains unchanged.
 */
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

        /**
         * The abstract method required by {@link AbstractSocketAppender}.
         * For the purpose of this test a trivial transformer is sufficient.
         */
        @Override
        public PreSerializationTransformer<Object> getPST() {
            return new PreSerializationTransformer<Object>() {
                @Override
                public byte[] transform(Object event) {
                    // Return an empty byte array – the content is irrelevant for this test.
                    return new byte[0];
                }
            };
        }
    }

    @Test
    public void testConnectionFailed() throws Exception {
        // Create a spy so we can verify the protected addError(...) call
        TestAppender appender = Mockito.spy(new TestAppender());

        // Mock the inner class SocketConnector (qualified with the enclosing class)
        AbstractSocketAppender.SocketConnector mockConnector =
                mock(AbstractSocketAppender.SocketConnector.class);

        // Stub the getters that AbstractSocketAppender.connectionFailed uses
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
        Field connectorField = AbstractSocketAppender.class.getDeclaredField("connector");
        connectorField.setAccessible(true);
        Object connectorValue = connectorField.get(appender);
        assertNull("Connector reference should be cleared after connection failure", connectorValue);
    }
}
