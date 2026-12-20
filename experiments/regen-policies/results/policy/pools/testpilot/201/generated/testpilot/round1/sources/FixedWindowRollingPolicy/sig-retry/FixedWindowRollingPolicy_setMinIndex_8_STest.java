package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FixedWindowRollingPolicy#setMinIndex(int)}.
 * The test verifies that the internal {@code minIndex} field is updated
 * and that {@code maxIndex} is **not** automatically changed when the new
 * {@code minIndex} exceeds the current {@code maxIndex}. This matches the
 * actual behaviour of {@link FixedWindowRollingPolicy}.
 */
public class FixedWindowRollingPolicy_setMinIndex_8_STest {

    @Test
    public void testSetMinIndex() throws Exception {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // initialise maxIndex to a known value
        policy.setMaxIndex(5);

        // set a minIndex lower than maxIndex – maxIndex should stay unchanged
        policy.setMinIndex(3);
        assertEquals(3, getIntField(policy, "minIndex"));
        assertEquals(5, getIntField(policy, "maxIndex"));

        // set a minIndex greater than the current maxIndex – maxIndex must stay unchanged
        policy.setMinIndex(7);
        assertEquals(7, getIntField(policy, "minIndex"));
        // maxIndex is not auto‑adjusted; it remains the value set earlier
        assertEquals(5, getIntField(policy, "maxIndex"));
    }

    /**
     * Utility method to read a private int field via reflection.
     */
    private static int getIntField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getInt(target);
    }
}
