package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.Socket;
import java.util.ArrayDeque;
import java.util.Queue;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultSocketConnector_call_1_SBDTest {

    /**
     * Verifies that {@link DefaultSocketConnector#call()} keeps trying to create a socket
     * until a non‑null socket is returned, and that the configured {@link DelayStrategy}
     * is consulted between attempts.
     */
    @Test
    public void testCall() throws Exception {
        // ----- arrange ---------------------------------------------------------

        // a mock DelayStrategy that always returns 0 ms (so the test runs fast)
        DelayStrategy mockDelay = Mockito.mock(DelayStrategy.class);
        Mockito.when(mockDelay.nextDelay()).thenReturn(0L);

        // a mock Socket that will be returned on the second attempt
        Socket mockSocket = Mockito.mock(Socket.class);

        // a queue that simulates the behaviour of createSocket():
        // first call -> null (failure), second call -> mockSocket (success)
        Queue<Socket> socketQueue = new ArrayDeque<>();
        socketQueue.add(null);
        socketQueue.add(mockSocket);

        // a concrete subclass that overrides createSocket() to pull from the queue
        class TestConnector extends DefaultSocketConnector {
            private final Queue<Socket> q;
            TestConnector(Queue<Socket> q) { this.q = q; }
            @Override
            protected Socket createSocket() {
                return q.poll();
            }
        }

        TestConnector connector = new TestConnector(socketQueue);
        connector.setRemoteHost("localhost");
        connector.setPort(12345);
        connector.setDelayStrategy(mockDelay);

        // ----- act -------------------------------------------------------------

        Socket result = connector.call();

        // ----- assert ----------------------------------------------------------

        // the returned socket must be the mock we queued as the successful one
        assertSame("call() should return the first non‑null socket", mockSocket, result);

        // verify that the delay strategy was consulted at least once (after the first failure)
        Mockito.verify(mockDelay, Mockito.atLeastOnce()).nextDelay();

        // ensure that createSocket was invoked twice (null then real socket)
        // we cannot verify directly because the method is overridden, but the queue size
        // after the call should be empty, confirming two polls.
        assertTrue("All queued sockets should have been consumed", socketQueue.isEmpty());
    }
}
