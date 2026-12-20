package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import java.net.Socket;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@link DefaultSocketConnector#call()} method.
 * The test verifies that the connector retries when {@code createSocket()}
 * initially returns {@code null} and eventually returns the first non‑null
 * {@link Socket} instance.
 */
public class DefaultSocketConnector_call_1_SBTest {

    @Test
    public void testCall() throws Exception {
        // Create a spy so we can stub protected methods.
        DefaultSocketConnector connector = Mockito.spy(new DefaultSocketConnector());

        // Prevent the real default‑field handling from interfering.
        Mockito.doNothing().when(connector).useDefaultsForMissingFields();

        // Prepare a mock Socket that will be returned on the second attempt.
        Socket mockSocket = Mockito.mock(Socket.class);

        // First call to createSocket() returns null, second call returns the mock.
        Mockito.doReturn(null)   // first attempt – simulate failure
               .doReturn(mockSocket) // second attempt – success
               .when(connector).createSocket();

        // Use a zero‑delay strategy so the test runs quickly.
        connector.setDelayStrategy(new FixedDelay(0));

        // Execute the method under test.
        Socket result = connector.call();

        // Verify that the returned socket is the one we supplied.
        assertSame("The connector should return the first non‑null socket", mockSocket, result);

        // Ensure that createSocket() was invoked exactly twice (null then success).
        Mockito.verify(connector, Mockito.times(2)).createSocket();
    }
}
