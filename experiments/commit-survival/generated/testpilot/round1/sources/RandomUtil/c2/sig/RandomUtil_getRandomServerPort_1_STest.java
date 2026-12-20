package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link RandomUtil#getRandomServerPort()}.
 */
public class RandomUtil_getRandomServerPort_1_STest {

    @Test
    public void testGetRandomServerPort() {
        // Obtain a random server port
        int port = RandomUtil.getRandomServerPort();

        // Verify that the port is within the typical non‑privileged range (1024‑65535)
        assertThat("Port should be in the valid range for a server socket",
                port, Matchers.allOf(
                        Matchers.greaterThanOrEqualTo(1024),
                        Matchers.lessThanOrEqualTo(65535)));

        // Additionally, ensure the value is positive (sanity check)
        assertTrue("Port should be a positive integer", port > 0);
    }
}
