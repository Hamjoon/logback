package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test class for {@link FixedWindowRollingPolicy#setMaxIndex(int)}.
 * The test verifies that the internal {@code maxIndex} field is updated
 * correctly when the setter is invoked.
 */
public class FixedWindowRollingPolicy_setMaxIndex_7_SBTest {

    /**
     * Uses reflection to read the private {@code maxIndex} field from a
     * {@link FixedWindowRollingPolicy} instance.
     */
    private static int getMaxIndexViaReflection(FixedWindowRollingPolicy policy) throws Exception {
        Field field = FixedWindowRollingPolicy.class.getDeclaredField("maxIndex");
        field.setAccessible(true);
        return (int) field.get(policy);
    }

    @Test
    public void testSetMaxIndex() throws Exception {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Verify the default value (as defined in the source: 7)
        assertEquals("Default maxIndex should be 7", 7, getMaxIndexViaReflection(policy));

        // Change to a positive value and verify
        policy.setMaxIndex(4);
        assertEquals("maxIndex should be updated to 4", 4, getMaxIndexViaReflection(policy));

        // Change to zero and verify
        policy.setMaxIndex(0);
        assertEquals("maxIndex should be updated to 0", 0, getMaxIndexViaReflection(policy));

        // Change to a negative value and verify (setter does not validate)
        policy.setMaxIndex(-2);
        assertEquals("maxIndex should be updated to -2", -2, getMaxIndexViaReflection(policy));
    }
}
