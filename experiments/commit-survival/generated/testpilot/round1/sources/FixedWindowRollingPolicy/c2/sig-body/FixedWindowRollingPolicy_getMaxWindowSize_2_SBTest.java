package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link FixedWindowRollingPolicy#getMaxWindowSize()}.
 * The method is protected, so we expose it via a subclass.
 */
public class FixedWindowRollingPolicy_getMaxWindowSize_2_SBTest {

    /**
     * Simple subclass that makes the protected {@code getMaxWindowSize()}
     * method publicly accessible.
     */
    private static class ExposedFixedWindowRollingPolicy extends FixedWindowRollingPolicy {
        public int exposeGetMaxWindowSize() {
            return super.getMaxWindowSize();
        }
    }

    @Test
    public void testGetMaxWindowSize() throws Exception {
        // Arrange: create an instance of the subclass.
        ExposedFixedWindowRollingPolicy policy = new ExposedFixedWindowRollingPolicy();

        // Act: invoke the method under test.
        int actual = policy.exposeGetMaxWindowSize();

        // Retrieve the expected constant value via reflection.
        Field maxWindowSizeField = FixedWindowRollingPolicy.class.getDeclaredField("MAX_WINDOW_SIZE");
        maxWindowSizeField.setAccessible(true);
        int expected = maxWindowSizeField.getInt(null); // static field, no instance needed

        // Assert: the method should return the constant defined in the class.
        assertEquals("FixedWindowRollingPolicy#getMaxWindowSize() should return the value of MAX_WINDOW_SIZE",
                     expected, actual);
    }
}
