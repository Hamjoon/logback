package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentTime_9_STest {

    @Test
    public void testGetCurrentTime() {
        // Create a mock of the abstract class that calls real methods.
        TimeBasedFileNamingAndTriggeringPolicyBase policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        long before = System.currentTimeMillis();
        long current = policy.getCurrentTime();
        long after = System.currentTimeMillis();

        // The returned time should be within the bounds of the surrounding system time calls.
        assertThat(current, Matchers.allOf(
                Matchers.greaterThanOrEqualTo(before),
                Matchers.lessThanOrEqualTo(after)
        ));
    }
}
