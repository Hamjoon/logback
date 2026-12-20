package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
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

/**
 * Fixed test for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getCurrentTime()}.
 *
 * The original test failed because {@code getCurrentTime()} returns the value of the
 * internal {@code now} field, which is initialised to {@code 0L} and only set when the
 * policy is started. By creating a real instance (via a CALLS_REAL_METHODS mock),
 * providing a {@link ContextBase}, and invoking {@code start()}, the {@code now}
 * field is populated with the current system time, allowing the assertions to pass.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentTime_9_STest {

    @Test
    public void testGetCurrentTime() {
        // Create a mock of the abstract class that calls real methods.
        TimeBasedFileNamingAndTriggeringPolicyBase<?> policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Provide a context required by the start() method.
        policy.setContext(new ContextBase());

        // Initialise the policy so that the internal 'now' field is set.
        policy.start();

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
