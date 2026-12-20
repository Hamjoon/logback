package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.net.Socket;

import static org.junit.Assert.*;

public class DefaultSocketConnector_call_1_SBDTest {

    /**
     * Verifies that {@link DefaultSocketConnector#call()} keeps trying to create a socket
     * until a non‑null socket is returned. The test uses a concrete subclass that
     * returns {@code null} on the first invocation of {@code createSocket()} and a
     * mock {@link Socket} on the second invocation. A {@link FixedDelay} of zero
     * milliseconds is used to avoid real sleeping.
     */
    @Test
    public void testCall() throws Exception {
        // Arrange – a connector that fails once then succeeds
        TestConnector connector = new TestConnector();

        // Act
        Socket socket = connector.call();

        // Assert – a non‑null socket is returned and exactly two attempts were made
        assertNotNull("call() should return a non‑null socket", socket);
        assertEquals("createSocket() should have been called twice", 2, connector.getCreateAttempts());
    }

    /**
     * Minimal concrete subclass that overrides the two protected hooks used by
     * {@link DefaultSocketConnector#call()}.
     */
    private static class TestConnector extends DefaultSocketConnector {
        private int attempts = 0;
        private final Socket mockSocket = Mockito.mock(Socket.class);

        TestConnector() throws Exception {
            // Use the constructor that accepts a DelayStrategy; FixedDelay(0) means no waiting.
            super(InetAddress.getByName("127.0.0.1"), 0, new FixedDelay(0));
        }

        @Override
        protected void useDefaultsForMissingFields() {
            // No defaults needed for this test.
        }

        @Override
        protected Socket createSocket() {
            attempts++;
            // First call returns null, second call returns a mock socket.
            return attempts == 2 ? mockSocket : null;
        }

        int getCreateAttempts() {
            return attempts;
        }
    }
}
