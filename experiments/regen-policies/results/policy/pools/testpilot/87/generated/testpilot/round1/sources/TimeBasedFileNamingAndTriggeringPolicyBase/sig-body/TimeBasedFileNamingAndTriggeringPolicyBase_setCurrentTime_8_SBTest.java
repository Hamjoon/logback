package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the {@code setCurrentTime(long)} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}. The method simply stores the
 * supplied value in the protected {@code artificialCurrentTime} field.  The test
 * creates a real (but otherwise un‑behaving) instance of the abstract class using
 * Mockito's {@code CALLS_REAL_METHODS} mode, invokes {@code setCurrentTime},
 * and then reads the private field via reflection to verify that the value was
 * stored correctly.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setCurrentTime_8_SBTest {

    @Test
    public void testSetCurrentTime() throws Exception {
        // Create a real instance of the abstract class – all concrete methods are real,
        // abstract methods are left as no‑ops (they will never be called in this test).
        TimeBasedFileNamingAndTriggeringPolicyBase<?> policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // The value we will set and later verify.
        long expectedTime = 1_617_123_456_789L; // an arbitrary epoch millisecond value

        // Invoke the method under test.
        policy.setCurrentTime(expectedTime);

        // Use reflection to read the protected field that stores the value.
        Field artificialCurrentTimeField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("artificialCurrentTime");
        artificialCurrentTimeField.setAccessible(true);
        long actualTime = (Long) artificialCurrentTimeField.get(policy);

        // Verify that the field now contains the value we set.
        assertEquals("The artificialCurrentTime field should be updated by setCurrentTime()", 
                     expectedTime, actualTime);
    }
}
