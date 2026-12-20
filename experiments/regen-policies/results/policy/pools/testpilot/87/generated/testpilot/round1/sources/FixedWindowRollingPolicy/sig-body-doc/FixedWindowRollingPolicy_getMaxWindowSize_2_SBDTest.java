package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FixedWindowRollingPolicy#getMaxWindowSize()}.
 */
public class FixedWindowRollingPolicy_getMaxWindowSize_2_SBDTest {

    /**
     * Subclass that makes the protected {@code getMaxWindowSize()} method
     * publicly accessible for testing.
     */
    private static class ExposedPolicy extends FixedWindowRollingPolicy {
        public int getMaxWindowSizePublic() {
            return super.getMaxWindowSize();
        }
    }

    @Test
    public void testGetMaxWindowSize() throws Exception {
        // Arrange: create an instance of the exposed subclass
        ExposedPolicy policy = new ExposedPolicy();

        // Act: invoke the method under test
        int actualMaxWindowSize = policy.getMaxWindowSizePublic();

        // Retrieve the expected constant value via reflection
        Field maxWindowSizeField = FixedWindowRollingPolicy.class.getDeclaredField("MAX_WINDOW_SIZE");
        maxWindowSizeField.setAccessible(true);
        int expectedMaxWindowSize = (int) maxWindowSizeField.get(null);

        // Assert: the method returns the constant defined in the class
        assertEquals("FixedWindowRollingPolicy#getMaxWindowSize() should return the class constant MAX_WINDOW_SIZE",
                expectedMaxWindowSize, actualMaxWindowSize);
    }
}
