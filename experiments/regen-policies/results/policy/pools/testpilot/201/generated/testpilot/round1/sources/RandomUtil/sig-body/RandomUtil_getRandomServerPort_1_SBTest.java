package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashSet;
import java.util.Set;

public class RandomUtil_getRandomServerPort_1_SBTest {

    @Test
    public void testGetRandomServerPort() {
        // Collect a sample of ports to verify range and variability
        Set<Integer> sampledPorts = new HashSet<>();

        for (int i = 0; i < 100; i++) {
            int port = RandomUtil.getRandomServerPort();

            // Verify the port is within the expected bounds: 1024 .. 21023
            assertThat(port, Matchers.allOf(
                    Matchers.greaterThanOrEqualTo(1024),
                    Matchers.lessThanOrEqualTo(21023)));

            sampledPorts.add(port);
        }

        // The method should produce more than one distinct value in a reasonable sample size
        assertTrue("Expected more than one distinct port value", sampledPorts.size() > 1);
    }
}
