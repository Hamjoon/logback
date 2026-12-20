package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FixedDelayTest {

    @Test
    public void testTwoArgumentConstructorFirstAndSubsequentDelays() {
        long initial = 5L;
        long subsequent = 10L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        // first call should return the initial delay
        long first = fd.nextDelay();
        assertThat(first, is(initial));

        // second call should return the subsequent delay
        long second = fd.nextDelay();
        assertThat(second, is(subsequent));

        // any further calls should keep returning the subsequent delay
        for (int i = 0; i < 3; i++) {
            assertThat(fd.nextDelay(), is(subsequent));
        }
    }

    @Test
    public void testSingleArgumentConstructorUsesSameDelayForAllCalls() {
        int delay = 7;
        FixedDelay fd = new FixedDelay(delay);

        // All calls should return the same delay value
        for (int i = 0; i < 5; i++) {
            long d = fd.nextDelay();
            assertThat(d, is((long) delay));
        }
    }

    @Test
    public void testZeroDelays() {
        FixedDelay fd = new FixedDelay(0L, 0L);

        // Zero delay should be returned consistently
        for (int i = 0; i < 4; i++) {
            assertThat(fd.nextDelay(), is(0L));
        }
    }

    @Test
    public void testNegativeDelaysArePreserved() {
        long initial = -3L;
        long subsequent = -8L;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertThat(fd.nextDelay(), is(initial));
        assertThat(fd.nextDelay(), is(subsequent));

        // Subsequent negative delay should remain constant
        for (int i = 0; i < 2; i++) {
            assertThat(fd.nextDelay(), is(subsequent));
        }
    }

    @Test
    public void testLargeLongValuesDoNotOverflow() {
        long initial = Long.MAX_VALUE - 1;
        long subsequent = Long.MAX_VALUE;
        FixedDelay fd = new FixedDelay(initial, subsequent);

        assertThat(fd.nextDelay(), is(initial));
        assertThat(fd.nextDelay(), is(subsequent));

        // Subsequent delay should stay at Long.MAX_VALUE
        for (int i = 0; i < 3; i++) {
            assertThat(fd.nextDelay(), is(subsequent));
        }
    }

    @Test
    public void testDelayStrategyInterfaceCompatibility() {
        DelayStrategy strategy = new FixedDelay(2, 4);
        // The reference type should still expose nextDelay()
        assertThat(strategy.nextDelay(), is(2L));
        assertThat(strategy.nextDelay(), is(4L));
        assertThat(strategy.nextDelay(), is(4L));
    }
}
