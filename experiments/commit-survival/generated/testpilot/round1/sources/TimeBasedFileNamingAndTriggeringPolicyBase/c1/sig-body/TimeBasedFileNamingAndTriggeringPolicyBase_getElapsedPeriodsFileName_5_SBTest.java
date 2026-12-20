package ch.qos.logback.core.rolling;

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
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getElapsedPeriodsFileName()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getElapsedPeriodsFileName_5_SBTest {

    @Test
    public void testGetElapsedPeriodsFileName() {
        // Create a real‑method mock of the abstract base class.
        TimeBasedFileNamingAndTriggeringPolicyBase policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the field should be null.
        assertNull("Elapsed periods file name should be null before it is set", policy.getElapsedPeriodsFileName());

        // Set a known value using the public setter.
        String expected = "logs/app-2023-01-01.log";
        policy.setElapsedPeriodsFileName(expected);

        // Verify that the getter returns exactly the value we set.
        assertEquals("Getter should return the value set via setter", expected, policy.getElapsedPeriodsFileName());

        // Change the value again to ensure the getter reflects updates.
        String another = "logs/app-2023-01-02.log";
        policy.setElapsedPeriodsFileName(another);
        assertEquals("Getter should reflect the most recent value", another, policy.getElapsedPeriodsFileName());
    }
}
