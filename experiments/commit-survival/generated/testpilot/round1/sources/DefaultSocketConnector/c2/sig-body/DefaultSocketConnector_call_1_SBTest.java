package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import java.net.Socket;
import java.util.ArrayDeque;
import java.util.Queue;
import static org.junit.Assert.*;

public class DefaultSocketConnector_call_1_SBTest {

    /**
     * A testable subclass of {@link DefaultSocketConnector} that allows us to
     * control the sockets returned by {@code createSocket()} and to inject a
     * deterministic {@link FixedDelay} strategy.
     */
    private static class TestableConnector extends DefaultSocketConnector {
        private final Queue<Socket> socketQueue;

        TestableConnector(Queue<Socket> socketQueue) {
            this.socketQueue = socketQueue;
            // Use a zero‑delay strategy so the test runs quickly.
            this.delayStrategy = new FixedDelay(0);
        }

        @Override
        protected void useDefaultsForMissingFields() {
            // No defaults needed for the test.
        }

        @Override
        protected Socket createSocket() {
            // Return the next socket (or null) from the queue.
            return socketQueue.poll();
        }
    }

    @Test
    public void testCall() throws Exception {
        // Prepare a queue that first yields null (forcing a retry) and then a mock socket.
        Queue<Socket> queue = new ArrayDeque<>();
        queue.add(null); // first attempt fails
        Socket expectedSocket = org.mockito.Mockito.mock(Socket.class);
        queue.add(expectedSocket); // second attempt succeeds

        // Instantiate the connector with the prepared queue.
        TestableConnector connector = new TestableConnector(queue);

        // Invoke the method under test.
        Socket actualSocket = connector.call();

        // Verify that the returned socket is the one we queued second.
        assertSame("DefaultSocketConnector.call() should return the first non‑null socket",
                expectedSocket, actualSocket);
    }
}
