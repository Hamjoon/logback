package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getElapsedPeriodsFileName()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getElapsedPeriodsFileName_5_SBTest {

    @Test
    public void testGetElapsedPeriodsFileName() throws Exception {
        // Create a real‑method mock of the abstract base class.
        TimeBasedFileNamingAndTriggeringPolicyBase policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the field should be null.
        assertNull("Elapsed periods file name should be null before it is set",
                policy.getElapsedPeriodsFileName());

        // Use reflection to set the (protected) field directly.
        Field field = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("elapsedPeriodsFileName");
        field.setAccessible(true);

        // Set a known value and verify the getter.
        String expected = "logs/app-2023-01-01.log";
        field.set(policy, expected);
        assertEquals("Getter should return the value set via reflection",
                expected, policy.getElapsedPeriodsFileName());

        // Change the value again to ensure the getter reflects updates.
        String another = "logs/app-2023-01-02.log";
        field.set(policy, another);
        assertEquals("Getter should reflect the most recent value",
                another, policy.getElapsedPeriodsFileName());
    }
}
