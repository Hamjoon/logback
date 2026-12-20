package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedRollingPolicy#start()}.
 *
 * The test verifies that the policy fails fast with an {@link IllegalStateException}
 * when the mandatory {@code fileNamePatternStr} property has not been set.
 */
public class TimeBasedRollingPolicy_start_1_SBTest {

    @Test(expected = IllegalStateException.class)
    public void testStartWhenFileNamePatternNotSetThrows() {
        // Create a fresh policy instance
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Provide a mock Context – the policy expects a non‑null context
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // Do NOT set fileNamePatternStr (the property that start() requires)

        // Invoke start(); the method should throw IllegalStateException with the
        // expected message constructed from the constants used in the implementation.
        policy.start();

        // The test will pass because the expected exception is declared in the @Test annotation.
    }
}
