package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.net.ServerSocket;

/**
 * Tests for {@link RandomUtil#getRandomServerPort()}.
 */
public class RandomUtil_getRandomServerPort_1_STest {

    @Test
    public void testGetRandomServerPort() {
        // Obtain a random server port
        int port = RandomUtil.getRandomServerPort();

        // The port must be a positive integer within the valid TCP/UDP port range
        assertTrue("Port should be positive", port > 0);
        assertThat("Port should be in the user‑available range",
                port, Matchers.allOf(
                        Matchers.greaterThanOrEqualTo(1024),
                        Matchers.lessThanOrEqualTo(65535)));

        // Verify that the returned port is actually free by trying to bind a ServerSocket to it.
        // If the bind fails, the port is not free and the test should fail.
        try (ServerSocket ss = new ServerSocket(port)) {
            // Successfully bound – the port is free.
        } catch (IOException e) {
            fail("Returned port " + port + " could not be bound: " + e.getMessage());
        }
    }
}
