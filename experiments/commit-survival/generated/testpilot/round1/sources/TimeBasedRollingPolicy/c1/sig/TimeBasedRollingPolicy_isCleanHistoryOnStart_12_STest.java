package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link TimeBasedRollingPolicy#isCleanHistoryOnStart()}.
 */
public class TimeBasedRollingPolicy_isCleanHistoryOnStart_12_STest {

    @Test
    public void testIsCleanHistoryOnStart() {
        // Create a policy instance (raw type is sufficient for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // By default the flag should be false
        assertThat("Default cleanHistoryOnStart should be false", policy.isCleanHistoryOnStart(), is(false));

        // Enable the flag and verify the getter reflects the change
        policy.setCleanHistoryOnStart(true);
        assertThat("After setting true, cleanHistoryOnStart should be true", policy.isCleanHistoryOnStart(), is(true));

        // Disable again and verify
        policy.setCleanHistoryOnStart(false);
        assertThat("After setting false again, cleanHistoryOnStart should be false", policy.isCleanHistoryOnStart(), is(false));
    }
}
