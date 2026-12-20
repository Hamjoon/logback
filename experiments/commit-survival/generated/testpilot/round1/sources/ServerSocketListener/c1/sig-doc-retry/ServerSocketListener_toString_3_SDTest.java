package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test – {@code ServerSocketListener} is abstract, so we create an
 * anonymous concrete subclass that implements the required abstract methods.
 * The {@code toString()} implementation is defined in the abstract class,
 * therefore the test can verify its behaviour without needing a full
 * implementation.
 */
public class ServerSocketListener_toString_3_SDTest {

    @Test
    public void testToString() {
        int testPort = 12345;

        // Create a minimal concrete instance of the abstract class.
        ServerSocketListener listener = new ServerSocketListener(testPort) {
            @Override
            public void onMessage(Object msg) {
                // No‑op implementation for the test.
            }

            @Override
            public void onException(Exception e) {
                // No‑op implementation for the test.
            }
        };

        String result = listener.toString();

        assertNotNull("toString() must not return null", result);
        assertThat(
                "toString() should contain the class name and the configured port",
                result,
                Matchers.allOf(
                        Matchers.startsWith("ServerSocketListener"),
                        Matchers.containsString(String.valueOf(testPort))
                )
        );
    }
}
