package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link RandomUtil#getRandomServerPort()}.
 */
public class RandomUtil_getRandomServerPort_1_SBTest {

    @Test
    public void testGetRandomServerPort() {
        // The method should return a port in the range [1024, 21023] (inclusive).
        final int lowerBound = 1024;
        final int upperBound = 1024 + 20000 - 1; // 21023

        Set<Integer> observedPorts = new HashSet<>();

        // Invoke the method multiple times to increase confidence in the range and randomness.
        for (int i = 0; i < 50; i++) {
            int port = RandomUtil.getRandomServerPort();

            // Verify the port is within the expected bounds.
            assertTrue("Port " + port + " is below the lower bound " + lowerBound, port >= lowerBound);
            assertTrue("Port " + port + " is above the upper bound " + upperBound, port <= upperBound);

            observedPorts.add(port);
        }

        // Very loosely check that we got more than one distinct value.
        // This is not a strict randomness test but guards against a constant return value.
        assertThat("Expected more than one distinct port value over several invocations",
                observedPorts.size(), Matchers.greaterThan(1));
    }
}
