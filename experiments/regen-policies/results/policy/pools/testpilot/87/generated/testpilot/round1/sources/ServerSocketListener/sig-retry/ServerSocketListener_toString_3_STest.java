package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link ServerSocketListener#toString()}.
 *
 * <p>The original test failed because {@code ServerSocketListener} is abstract
 * and does not expose a {@code setPort(int)} method.  This version creates an
 * anonymous concrete subclass, injects the desired port value via reflection,
 * and then verifies that the {@code toString()} output contains the expected
 * information.</p>
 */
public class ServerSocketListener_toString_3_STest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a concrete instance of the abstract class
        ServerSocketListener listener = new ServerSocketListener() {
            @Override public void start() { /* no‑op */ }
            @Override public void stop()  { /* no‑op */ }
            @Override public void run()   { /* no‑op */ }
        };

        // The port field is defined in the abstract class (named "port").
        // Use reflection to set it to a known value.
        int testPort = 54321;
        Field portField = ServerSocketListener.class.getDeclaredField("port");
        portField.setAccessible(true);
        portField.setInt(listener, testPort);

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
