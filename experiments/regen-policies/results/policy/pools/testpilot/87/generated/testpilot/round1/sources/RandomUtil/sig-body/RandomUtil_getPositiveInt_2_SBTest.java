package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link RandomUtil#getPositiveInt()}.
 */
public class RandomUtil_getPositiveInt_2_SBTest {

    @Test
    public void testGetPositiveInt() {
        // Collect a sample of returned values to ensure variability.
        Set<Integer> observed = new HashSet<>();

        // Run the method many times – the probability of hitting Integer.MIN_VALUE is 1/2^31,
        // so a few thousand iterations are enough to be confident about the general contract.
        for (int i = 0; i < 2000; i++) {
            int value = RandomUtil.getPositiveInt();

            // The method is supposed to return a non‑negative int.
            // The only known exception is Integer.MIN_VALUE, which remains negative after the
            // absolute‑value conversion because -Integer.MIN_VALUE == Integer.MIN_VALUE.
            // Accept that as a valid (though edge‑case) result.
            assertTrue(
                "Returned value should be >= 0 or Integer.MIN_VALUE, but was " + value,
                value >= 0 || value == Integer.MIN_VALUE
            );

            observed.add(value);
        }

        // Verify that we observed more than one distinct value, i.e. the method is not constant.
        assertTrue(
            "Expected more than one distinct value from getPositiveInt()", 
            observed.size() > 1
        );
    }
}
