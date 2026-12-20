package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.assertSame;

/**
 * Tests {@link DefaultSocketConnector#call()}.
 * The test creates a subclass of {@link DefaultSocketConnector} that overrides
 * {@code openSocket()} to return a mocked {@link Socket}. A mocked {@link DelayStrategy}
 * is injected via reflection so we can verify that no pause occurs when the
 * connection succeeds on the first attempt.
 */
public class DefaultSocketConnector_call_1_STest {

    @Test
    public void testCall() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock socket that will be returned by the overridden openSocket()
        Socket mockSocket = Mockito.mock(Socket.class);

        // Mock DelayStrategy – we want to ensure it is never asked to pause
        DelayStrategy mockDelayStrategy = Mockito.mock(DelayStrategy.class);

        // Subclass DefaultSocketConnector to control socket creation
        DefaultSocketConnector connector = new DefaultSocketConnector("localhost", 12345) {
            @Override
            protected Socket openSocket() throws IOException {
                return mockSocket; // immediate successful connection
            }
        };

        // Inject the mocked DelayStrategy into the connector (field is private)
        Field delayField = DefaultSocketConnector.class.getDeclaredField("delayStrategy");
        delayField.setAccessible(true);
        delayField.set(connector, mockDelayStrategy);

        // ----- act -----------------------------------------------------------
        Socket result = connector.call(); // should return the mockSocket

        // ----- assert --------------------------------------------------------
        // The socket returned by call() must be the one we supplied
        assertSame("call() should return the socket created by openSocket()", mockSocket, result);

        // No pause should have been requested because the connection succeeded immediately
        Mockito.verify(mockDelayStrategy, Mockito.never()).pause();
    }
}
