package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests for {@link RandomUtil#getPositiveInt()}.
 */
public class RandomUtil_getPositiveInt_2_STest {

    @Test
    public void testGetPositiveInt() {
        // Collect a sample of values to verify they are non‑negative and not constant.
        Set<Integer> observed = new HashSet<>();

        for (int i = 0; i < 100; i++) {
            int value = RandomUtil.getPositiveInt();

            // The method should never return a negative number.
            assertThat("Returned value should be >= 0", value, Matchers.greaterThanOrEqualTo(0));

            observed.add(value);
        }

        // Very unlikely that 100 calls would all return the same value; this guards against a stub implementation.
        assertTrue("Expected more than one distinct value over 100 calls", observed.size() > 1);
    }
}
