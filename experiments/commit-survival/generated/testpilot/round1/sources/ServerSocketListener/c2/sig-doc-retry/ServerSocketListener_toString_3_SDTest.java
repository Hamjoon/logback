package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.Socket;

/**
 * Tests for {@link ServerSocketListener#toString()}.
 */
public class ServerSocketListener_toString_3_SDTest {

    /**
     * Minimal concrete implementation of the abstract {@link ServerSocketListener}
     * used only for exercising {@code toString()}.
     */
    private static class TestListener extends ServerSocketListener {
        TestListener(int port) {
            super(port);
        }

        @Override
        public void onAccept(Socket socket) {
            // No‑op – this test does not need to handle connections.
        }
    }

    @Test
    public void testToString() {
        // Arrange: create a listener on a known port
        int testPort = 12345;
        ServerSocketListener listener = new TestListener(testPort);

        // Act: obtain the string representation
        String description = listener.toString();

        // Assert: the result is non‑null and contains expected information
        assertNotNull("toString() should not return null", description);
        // It should contain the simple class name
        assertThat(description, Matchers.containsString(ServerSocketListener.class.getSimpleName()));
        // It should contain the port we supplied
        assertThat(description, Matchers.containsString(Integer.toString(testPort)));
    }
}
