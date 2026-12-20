package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.Socket;

/**
 * Tests the {@link ServerSocketListener#toString()} implementation.
 */
public class ServerSocketListener_toString_3_SDTest {

    @Test
    public void testToString() {
        // Arrange: create a listener on a known port.
        int testPort = 12345;

        // ServerSocketListener is abstract, so we create an anonymous concrete subclass
        // that provides a no‑op implementation of the abstract {@code processSocket} method.
        ServerSocketListener listener = new ServerSocketListener(testPort) {
            @Override
            protected void processSocket(Socket socket) {
                // no‑op for testing purposes
            }
        };

        // Act: obtain the string representation.
        String description = listener.toString();

        // Assert: the description must contain the class name and the configured port.
        assertNotNull("toString() must not return null", description);
        assertThat("toString() should contain the class name",
                description, Matchers.containsString("ServerSocketListener"));
        assertThat("toString() should contain the configured port",
                description, Matchers.containsString(String.valueOf(testPort)));
    }
}
