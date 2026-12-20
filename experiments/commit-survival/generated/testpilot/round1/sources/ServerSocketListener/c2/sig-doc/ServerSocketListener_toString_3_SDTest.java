package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ServerSocketListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ServerSocketListener#toString()}.
 */
public class ServerSocketListener_toString_3_SDTest {

    @Test
    public void testToString() {
        // Arrange: create a listener on a known port
        int testPort = 12345;
        ServerSocketListener listener = new ServerSocketListener(testPort);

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
