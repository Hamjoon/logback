package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultSocketConnector_call_1_STest {

    /**
     * Verify that {@link DefaultSocketConnector#call()} retries after a failure,
     * invokes the supplied {@link DelayStrategy}, and eventually returns the
     * successfully created {@link Socket}.
     */
    @Test
    public void testCall() throws Exception {
        // Arrange ------------------------------------------------------------
        DelayStrategy mockDelay = Mockito.mock(DelayStrategy.class);
        Socket mockSocket = Mockito.mock(Socket.class);

        // A concrete subclass that simulates a failure on the first attempt
        // and succeeds on the second.
        class TestConnector extends DefaultSocketConnector {
            private int attempts = 0;
            private final Socket socketToReturn;

            TestConnector(InetAddress address, int port, DelayStrategy ds, Socket socket) {
                super(address, port, ds);
                this.socketToReturn = socket;
            }

            @Override
            protected Socket createSocket() throws IOException {
                attempts++;
                if (attempts == 1) {
                    // Simulate a transient connection problem.
                    throw new IOException("simulated first‑attempt failure");
                }
                // Second attempt succeeds.
                return socketToReturn;
            }

            int getAttempts() {
                return attempts;
            }
        }

        InetAddress address = InetAddress.getByName("localhost");
        TestConnector connector = new TestConnector(address, 12345, mockDelay, mockSocket);

        // Act ----------------------------------------------------------------
        Socket result = connector.call();

        // Assert -------------------------------------------------------------
        // The socket returned should be the mock we supplied.
        assertSame(
                "call() should return the socket created on the successful attempt",
                mockSocket, result);

        // Exactly one pause should have been performed (after the first failure).
        Mockito.verify(mockDelay, Mockito.times(1)).pause();

        // Two attempts: one failure, one success.
        assertThat("connector should have tried twice", connector.getAttempts(), is(2));
    }
}
