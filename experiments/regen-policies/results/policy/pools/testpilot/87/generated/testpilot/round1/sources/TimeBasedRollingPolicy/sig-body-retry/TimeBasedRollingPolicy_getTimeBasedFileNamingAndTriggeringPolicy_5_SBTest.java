package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.helper.TimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link TimeBasedRollingPolicy#getTimeBasedFileNamingAndTriggeringPolicy()}
 * accessor. The test verifies that after a proper start the accessor returns a
 * non‑null {@code TimeBasedFileNamingAndTriggeringPolicy} instance, that the same
 * instance is returned on subsequent calls, and that the concrete class is the
 * expected one.
 */
public class TimeBasedRollingPolicy_getTimeBasedFileNamingAndTriggeringPolicy_5_SBTest {

    @Test
    public void testGetTimeBasedFileNamingAndTriggeringPolicy() {
        // Create the policy and give it a minimal, valid configuration.
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        // A simple pattern that satisfies the internal validation logic.
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // The parent appender is required for the policy to start; we can mock it.
        @SuppressWarnings("unchecked")
        RollingFileAppender<String> parent = Mockito.mock(RollingFileAppender.class);
        policy.setParent(parent);

        // Start the policy – this triggers the creation of the internal
        // TimeBasedFileNamingAndTriggeringPolicy instance.
        policy.start();
        assertTrue("Policy should be started", policy.isStarted());

        // Retrieve the naming & triggering policy via the accessor under test.
        TimeBasedFileNamingAndTriggeringPolicy<String> namingPolicy =
                policy.getTimeBasedFileNamingAndTriggeringPolicy();

        // Basic sanity checks.
        assertNotNull("The naming & triggering policy must not be null after start()", namingPolicy);
        // The concrete class name contains the expected simple name.
        assertThat(namingPolicy.getClass().getSimpleName(),
                Matchers.containsString("TimeBasedFileNamingAndTriggeringPolicy"));
        // Subsequent calls must return the same instance (no re‑creation).
        assertSame("Repeated calls should return the same instance",
                namingPolicy, policy.getTimeBasedFileNamingAndTriggeringPolicy());

        // Clean up.
        policy.stop();
        assertFalse("Policy should be stopped", policy.isStarted());
    }
}
