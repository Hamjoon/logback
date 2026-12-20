package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests the {@link DefaultSocketConnector#call()} method.
 * The test verifies that the connector keeps trying to create a socket
 * until a non‑null socket is returned.
 */
public class DefaultSocketConnector_call_1_SBTest {

    @Test
    public void testCall() throws Exception {
        // --- arrange ---------------------------------------------------------

        // a mock socket that will be returned on the second attempt
        Socket mockSocket = Mockito.mock(Socket.class);

        // a spy of DefaultSocketConnector that overrides createSocket()
        // The first call returns null, the second call returns the mock socket.
        DelayStrategy zeroDelay = new FixedDelay(0);
        DefaultSocketConnector connector = new DefaultSocketConnector(
                InetAddress.getByName("127.0.0.1"), // dummy address
                0,                                 // dummy port
                zeroDelay) {                      // we already want a zero delay
            private final AtomicInteger callCount = new AtomicInteger(0);

            @Override
            protected Socket createSocket() {
                // first invocation -> failure (null)
                // second invocation -> success (mockSocket)
                return callCount.getAndIncrement() == 0 ? null : mockSocket;
            }
        };

        // --- act -------------------------------------------------------------

        Socket result = connector.call();

        // --- assert ----------------------------------------------------------

        assertSame(
                "The socket returned by call() should be the mock socket created on the second attempt",
                mockSocket,
                result);
    }
}
