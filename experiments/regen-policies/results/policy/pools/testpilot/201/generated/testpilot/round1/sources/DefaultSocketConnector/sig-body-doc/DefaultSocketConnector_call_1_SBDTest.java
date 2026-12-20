package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.Socket;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@link DefaultSocketConnector#call()} method.
 * The connector is exercised with a custom implementation of {@code createSocket()}
 * that returns {@code null} on the first call and a mocked {@link Socket} on the second.
 * A {@link FixedDelay} of zero milliseconds is used to avoid real sleeping.
 */
public class DefaultSocketConnector_call_1_SBDTest {

    @Test
    public void testCall() throws Exception {
        // Arrange: a mock socket that will be returned on the second attempt
        Socket mockSocket = Mockito.mock(Socket.class);

        // Create a connector that overrides createSocket() to simulate a transient failure
        DefaultSocketConnector connector = new DefaultSocketConnector() {
            private int attempts = 0;

            @Override
            protected Socket createSocket() {
                attempts++;
                // first attempt fails (null), second succeeds (mockSocket)
                return attempts == 2 ? mockSocket : null;
            }
        };

        // Use a zero‑delay strategy so the loop does not actually sleep
        connector.setDelayStrategy(new FixedDelay(0));

        // Act: invoke the method under test
        Socket result = connector.call();

        // Assert: the socket returned is the one created on the second attempt
        assertSame("Connector should return the socket created on the second attempt", mockSocket, result);
    }
}
