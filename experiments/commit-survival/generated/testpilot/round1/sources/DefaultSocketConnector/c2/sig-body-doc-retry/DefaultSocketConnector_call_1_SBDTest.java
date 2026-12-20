package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;

import java.net.InetAddress;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link DefaultSocketConnector#call()} method.
 * The test verifies that the method keeps trying to create a socket until a non‑null
 * socket is returned and then returns that socket.
 */
public class DefaultSocketConnector_call_1_SBDTest {

    /**
     * A concrete {@link DefaultSocketConnector} that allows us to control the behaviour
     * of {@code createSocket()} and to avoid the default delay handling.
     */
    private static class TestConnector extends DefaultSocketConnector {
        private final int failAttempts;
        private final Socket successfulSocket;
        private int invocationCount = 0;

        TestConnector(int failAttempts, Socket successfulSocket) throws Exception {
            // use a zero‑delay strategy so the test runs instantly
            super(InetAddress.getByName("127.0.0.1"), 0, new FixedDelay(0L));
            this.failAttempts = failAttempts;
            this.successfulSocket = successfulSocket;
        }

        @Override
        protected Socket createSocket() {
            invocationCount++;
            // first {@code failAttempts} calls return null, afterwards return the mock socket
            return invocationCount > failAttempts ? successfulSocket : null;
        }

        @Override
        protected void useDefaultsForMissingFields() {
            // suppress any default initialisation – not needed for the test
        }

        int getInvocationCount() {
            return invocationCount;
        }
    }

    @Test
    public void testCall() throws Exception {
        // Arrange: a mock socket that will be returned after two failed attempts
        Socket mockSocket = mock(Socket.class);
        int failAttempts = 2;
        TestConnector connector = new TestConnector(failAttempts, mockSocket);

        // Act: invoke the method under test
        Socket result = connector.call();

        // Assert: the returned socket is the mock we supplied
        assertSame("call() should return the socket created on the successful attempt",
                mockSocket, result);
        // Also verify that createSocket() was invoked the expected number of times
        assertEquals("createSocket() should be called failAttempts + 1 times",
                failAttempts + 1, connector.getInvocationCount());
    }
}
