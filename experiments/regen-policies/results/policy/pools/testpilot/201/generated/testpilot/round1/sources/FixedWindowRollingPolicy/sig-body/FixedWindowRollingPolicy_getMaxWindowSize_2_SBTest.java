package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link FixedWindowRollingPolicy#getMaxWindowSize()}.
 * The method is protected, so we expose it via a subclass.
 */
public class FixedWindowRollingPolicy_getMaxWindowSize_2_SBTest {

    /**
     * Subclass that makes the protected {@code getMaxWindowSize()} method public.
     */
    private static class ExposedFixedWindowRollingPolicy extends FixedWindowRollingPolicy {
        public int exposeGetMaxWindowSize() {
            return super.getMaxWindowSize();
        }
    }

    @Test
    public void testGetMaxWindowSize() throws Exception {
        // Obtain the expected constant value via reflection.
        Field maxWindowSizeField = FixedWindowRollingPolicy.class.getDeclaredField("MAX_WINDOW_SIZE");
        maxWindowSizeField.setAccessible(true);
        int expected = maxWindowSizeField.getInt(null); // static field, no instance needed

        // Use the subclass to call the protected method.
        ExposedFixedWindowRollingPolicy policy = new ExposedFixedWindowRollingPolicy();
        int actual = policy.exposeGetMaxWindowSize();

        // Verify that the method returns the constant defined in the class.
        assertEquals("FixedWindowRollingPolicy#getMaxWindowSize() should return the value of MAX_WINDOW_SIZE",
                expected, actual);
    }
}
