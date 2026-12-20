package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimeBasedRollingPolicy_setCleanHistoryOnStart_13_SBDTest {

    @Test
    public void testSetCleanHistoryOnStart() {
        // Arrange: create a fresh policy instance
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // The default value should be false (as documented)
        assertThat("Default cleanHistoryOnStart should be false",
                policy.isCleanHistoryOnStart(), is(false));

        // Act: enable clean‑history‑on‑start
        policy.setCleanHistoryOnStart(true);

        // Assert: the internal flag must now be true
        assertThat("After setting, cleanHistoryOnStart should be true",
                policy.isCleanHistoryOnStart(), is(true));

        // Act again: disable it
        policy.setCleanHistoryOnStart(false);

        // Assert: the flag must be false again
        assertThat("After resetting, cleanHistoryOnStart should be false",
                policy.isCleanHistoryOnStart(), is(false));
    }
}
