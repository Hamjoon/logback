package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link RandomUtil#getRandomServerPort()}.
 */
public class RandomUtil_getRandomServerPort_1_SBTest {

    @Test
    public void testGetRandomServerPort() {
        // The method should return a port in the range [1024, 1024+20000-1] = [1024, 21023]
        final int lowerBound = 1024;
        final int upperBound = 1024 + 20000 - 1; // 21023

        Set<Integer> observed = new HashSet<>();

        // Call the method several times to increase confidence in the range and randomness
        for (int i = 0; i < 50; i++) {
            int port = RandomUtil.getRandomServerPort();

            // Verify the port is within the expected bounds
            assertTrue("Port " + port + " is below the lower bound " + lowerBound, port >= lowerBound);
            assertTrue("Port " + port + " is above the upper bound " + upperBound, port <= upperBound);

            observed.add(port);
        }

        // Very loosely assert that we have seen more than one distinct value.
        // This is not a strict guarantee of randomness but catches obvious bugs.
        assertTrue("Expected more than one distinct port value over 50 invocations", observed.size() > 1);
    }
}
