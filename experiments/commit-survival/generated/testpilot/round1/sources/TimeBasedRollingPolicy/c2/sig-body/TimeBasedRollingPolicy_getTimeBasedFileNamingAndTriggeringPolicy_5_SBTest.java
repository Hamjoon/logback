package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link TimeBasedRollingPolicy#getTimeBasedFileNamingAndTriggeringPolicy()}
 * accessor. The test creates a real {@link TimeBasedRollingPolicy}, configures the
 * minimal required properties, starts it and then verifies that the accessor
 * returns a non‑null instance of {@link TimeBasedFileNamingAndTriggeringPolicy}
 * and that repeated calls return the same object.
 */
public class TimeBasedRollingPolicy_getTimeBasedFileNamingAndTriggeringPolicy_5_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetTimeBasedFileNamingAndTriggeringPolicy() {
        // Create the policy and a real Context (no need for a mock here)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        Context context = new ContextBase();

        // Minimal configuration required for start()
        policy.setContext(context);
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // Start the policy – this will initialise the internal
        // timeBasedFileNamingAndTriggeringPolicy field.
        policy.start();

        // Retrieve the policy via the accessor under test
        TimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicy =
                policy.getTimeBasedFileNamingAndTriggeringPolicy();

        // Verify that the accessor returns a non‑null object
        assertNotNull("The TimeBasedFileNamingAndTriggeringPolicy should be initialised", namingPolicy);

        // Verify that the returned object is of the expected type
        assertThat("Returned object should be a TimeBasedFileNamingAndTriggeringPolicy",
                namingPolicy, Matchers.instanceOf(TimeBasedFileNamingAndTriggeringPolicy.class));

        // Verify that repeated calls return the same instance (i.e. the accessor is not creating a new object)
        assertSame("Subsequent calls should return the same instance",
                namingPolicy, policy.getTimeBasedFileNamingAndTriggeringPolicy());

        // Clean up
        policy.stop();
    }
}
