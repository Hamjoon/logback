package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link RandomUtil#getRandomServerPort()}.
 */
public class RandomUtil_getRandomServerPort_1_SBTest {

    @Test
    public void testGetRandomServerPort() {
        // Invoke the method under test
        int port = RandomUtil.getRandomServerPort();

        // The port must be in the range [1024, 21023] inclusive.
        // random.nextInt(20000) yields 0‑19999, then we add 1024.
        assertThat("Port should be >= 1024", port, Matchers.greaterThanOrEqualTo(1024));
        assertThat("Port should be < 21024", port, Matchers.lessThan(21024));
    }
}
