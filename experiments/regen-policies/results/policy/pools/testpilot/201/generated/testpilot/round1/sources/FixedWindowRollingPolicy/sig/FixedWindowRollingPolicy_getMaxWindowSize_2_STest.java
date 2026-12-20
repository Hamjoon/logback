package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link FixedWindowRollingPolicy#getMaxWindowSize()}.
 */
public class FixedWindowRollingPolicy_getMaxWindowSize_2_STest {

    @Test
    public void testGetMaxWindowSize() throws Exception {
        // Arrange: create a policy with a known maxIndex
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(new ContextBase());
        // The pattern must contain an integer token (%i) for FixedWindowRollingPolicy
        policy.setFileNamePattern("test.%i.log");
        // Set maxIndex to a deterministic value
        policy.setMaxIndex(3); // expected window size = maxIndex + 1 = 4
        policy.start();

        // Act: invoke the protected getMaxWindowSize() via reflection
        Method getMaxWindowSizeMethod = FixedWindowRollingPolicy.class
                .getDeclaredMethod("getMaxWindowSize");
        getMaxWindowSizeMethod.setAccessible(true);
        int maxWindowSize = (Integer) getMaxWindowSizeMethod.invoke(policy);

        // Assert: the computed window size matches the expectation
        assertEquals("maxWindowSize should be maxIndex + 1", 4, maxWindowSize);
    }
}
