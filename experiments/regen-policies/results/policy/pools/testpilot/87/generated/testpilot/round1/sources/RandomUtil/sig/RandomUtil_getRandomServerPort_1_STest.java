package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.ServerSocket;
import java.io.IOException;

/**
 * Test class for {@link RandomUtil#getRandomServerPort()}.
 */
public class RandomUtil_getRandomServerPort_1_STest {

    @Test
    public void testGetRandomServerPort() {
        // Obtain a random server port.
        int port = RandomUtil.getRandomServerPort();

        // Verify that the port lies within the valid non‑privileged range.
        assertThat(port, Matchers.allOf(
                Matchers.greaterThanOrEqualTo(1024),
                Matchers.lessThanOrEqualTo(65535)));

        // Verify that the returned port is actually free by trying to bind a ServerSocket to it.
        try (ServerSocket ss = new ServerSocket(port)) {
            // If we reach this point the socket was successfully bound, meaning the port was free.
            assertTrue("ServerSocket should be bound", ss.isBound());
        } catch (IOException e) {
            fail("Port " + port + " should be free but binding failed: " + e.getMessage());
        }
    }
}
