package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ServerSocketListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ServerSocketListener_toString_3_STest {

    @Test
    public void testToString() {
        // Arrange: create a listener and configure a known port
        ServerSocketListener listener = new ServerSocketListener();
        int testPort = 54321;
        listener.setPort(testPort);

        // Act: obtain the string representation
        String description = listener.toString();

        // Assert: the description is not null, starts with the class name,
        // and contains the configured port value.
        assertNotNull("toString() should not return null", description);
        assertThat("String should start with the class name",
                description, Matchers.startsWith("ServerSocketListener"));
        assertThat("String should contain the configured port",
                description, Matchers.containsString(String.valueOf(testPort)));
    }
}
