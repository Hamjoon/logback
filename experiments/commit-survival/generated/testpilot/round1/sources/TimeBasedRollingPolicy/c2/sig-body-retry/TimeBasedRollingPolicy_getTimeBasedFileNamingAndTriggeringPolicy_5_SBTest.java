package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy;
import ch.qos.logback.core.rolling.RollingFileAppender;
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
 *
 * <p>The original test failed with a {@code NullPointerException} because
 * {@link TimeBasedRollingPolicy} expects a parent {@link RollingFileAppender}
 * (or any {@link ch.qos.logback.core.FileAppender}) to be set before it is
 * started.  The fix creates a minimal {@code RollingFileAppender},
 * wires it to the policy via {@code setParent(...)} and {@code setRollingPolicy(...)},
 * and then starts the policy.</p>
 */
public class TimeBasedRollingPolicy_getTimeBasedFileNamingAndTriggeringPolicy_5_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetTimeBasedFileNamingAndTriggeringPolicy() {
        // Create a real Context
        Context context = new ContextBase();

        // Create the TimeBasedRollingPolicy instance
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Minimal configuration required for start()
        policy.setContext(context);
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // Create a minimal RollingFileAppender and wire it to the policy.
        // The parent appender must be set because TimeBasedRollingPolicy
        // accesses its parent during start().
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setFile("test.log");               // dummy file, never written
        appender.setRollingPolicy(policy);
        // The policy needs a reference to its parent appender.
        policy.setParent(appender);

        // Now start the policy – it will initialise the internal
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
        appender.stop();
    }
}
