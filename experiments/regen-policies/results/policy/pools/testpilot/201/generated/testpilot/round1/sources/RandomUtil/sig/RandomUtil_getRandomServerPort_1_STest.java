package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.ServerSocket;
import java.io.IOException;

/**
 * Test class for {@link RandomUtil#getRandomServerPort()}.
 */
public class RandomUtil_getRandomServerPort_1_STest {

    @Test
    public void testGetRandomServerPort() throws IOException {
        // Obtain a random server port
        int port = RandomUtil.getRandomServerPort();

        // Basic sanity checks on the returned value
        assertTrue("Port should be a positive number", port > 0);
        assertTrue("Port should be within the valid TCP range (0‑65535)", port <= 65535);

        // Verify that the port is actually free by trying to bind a ServerSocket to it.
        // If the port is already in use, the test should fail.
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            // If we reach this point, the port was free and successfully bound.
            assertEquals("Bound port should match the returned random port", port, serverSocket.getLocalPort());
        } catch (IOException e) {
            fail("The port returned by getRandomServerPort() (" + port + ") could not be bound: " + e.getMessage());
        }
    }
}
