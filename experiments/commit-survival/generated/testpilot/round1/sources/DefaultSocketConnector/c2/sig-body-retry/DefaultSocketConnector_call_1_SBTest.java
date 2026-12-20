package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayDeque;
import java.util.Queue;

import static org.junit.Assert.*;

public class DefaultSocketConnector_call_1_SBTest {

    /**
     * A testable subclass of {@link DefaultSocketConnector} that allows us to
     * control the sockets returned by {@code createSocket()} and to use a
     * zero‑delay strategy so the test runs quickly.
     */
    private static class TestableConnector extends DefaultSocketConnector {
        private final Queue<Socket> socketQueue;

        TestableConnector(Queue<Socket> socketQueue) throws Exception {
            // Use the constructor that accepts a {@link DelayStrategy}.
            // The address/port values are irrelevant because we override
            // {@code createSocket()}.
            super(InetAddress.getByName("127.0.0.1"), 0, new FixedDelay(0));
            this.socketQueue = socketQueue;
        }

        @Override
        protected Socket createSocket() throws IOException {
            // Return the next socket (or null) from the queue.
            return socketQueue.poll();
        }
    }

    @Test
    public void testCall() throws Exception {
        // Prepare a queue that first yields null (forcing a retry) and then a mock socket.
        Queue<Socket> queue = new ArrayDeque<>();
        queue.add(null); // first attempt fails
        Socket expectedSocket = Mockito.mock(Socket.class);
        queue.add(expectedSocket); // second attempt succeeds

        // Instantiate the connector with the prepared queue.
        TestableConnector connector = new TestableConnector(queue);

        // Invoke the method under test.
        Socket actualSocket = connector.call();

        // Verify that the returned socket is the one we queued second.
        assertSame(
                "DefaultSocketConnector.call() should return the first non‑null socket",
                expectedSocket,
                actualSocket
        );
    }
}
