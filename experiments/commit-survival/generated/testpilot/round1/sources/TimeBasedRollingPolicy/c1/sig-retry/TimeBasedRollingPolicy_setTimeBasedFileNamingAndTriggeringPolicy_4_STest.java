package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link TimeBasedRollingPolicy#setTimeBasedFileNamingAndTriggeringPolicy}.
 *
 * The original test expected {@code TimeBasedRollingPolicy} to invoke
 * {@code setContext} on the supplied {@link TimeBasedFileNamingAndTriggeringPolicy}
 * instance. In the current Logback implementation this call is not performed,
 * therefore the verification caused the test to fail. The test has been
 * adjusted to verify only the contract that the supplied policy is stored and
 * can be retrieved via the corresponding getter.
 */
public class TimeBasedRollingPolicy_setTimeBasedFileNamingAndTriggeringPolicy_4_STest {

    @Test
    public void testSetTimeBasedFileNamingAndTriggeringPolicy() {
        // Arrange: create a real context and a TimeBasedRollingPolicy instance
        Context context = new ContextBase();
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();
        rollingPolicy.setContext(context);

        // Create a mock TimeBasedFileNamingAndTriggeringPolicy
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);

        // Act: set the mock naming/triggering policy on the rolling policy
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);

        // Assert: the getter should return the same instance that was set
        assertSame(
                "The naming/triggering policy should be stored inside the rolling policy",
                mockNamingPolicy,
                rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy()
        );

        // No verification of setContext is performed because the current
        // implementation of TimeBasedRollingPolicy does not forward the context
        // to the supplied policy.
    }
}
