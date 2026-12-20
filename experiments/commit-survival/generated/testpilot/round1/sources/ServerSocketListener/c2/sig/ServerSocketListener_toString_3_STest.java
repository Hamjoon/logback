package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.ServerSocket;

/**
 * Tests the {@link ServerSocketListener#toString()} implementation.
 * The exact format of the string is not asserted; instead we verify that
 * it contains the expected port and thread name information.
 */
public class ServerSocketListener_toString_3_STest {

    @Test
    public void testToString() {
        // Arrange: create a mock ServerSocket and known constructor arguments
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        int port = 12345;
        String threadName = "TestThread";

        // Act: instantiate the listener and obtain its string representation
        ServerSocketListener listener = new ServerSocketListener(mockSocket, port, threadName);
        String result = listener.toString();

        // Assert: the result should not be null and must contain the port and thread name
        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.allOf(
                Matchers.containsString("port=" + port),
                Matchers.containsString("threadName=" + threadName)
        ));

        // Clean‑up (not strictly necessary for a mock, but mirrors typical usage)
        CloseUtil.closeQuietly(listener);
    }
}
