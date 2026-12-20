package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getCurrentTime()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentTime_9_SBTest {

    @Test
    public void testGetCurrentTime() throws Exception {
        // Create a real‑method mock of the abstract class – abstract methods will return defaults,
        // but concrete methods (including getCurrentTime) will execute real code.
        TimeBasedFileNamingAndTriggeringPolicyBase<?> policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // 1. Default behaviour – artificialCurrentTime is not set (value = -1)
        // -----------------------------------------------------------------
        long before = System.currentTimeMillis();
        long current = policy.getCurrentTime();
        long after = System.currentTimeMillis();

        // The returned value must be the system time at the moment of the call.
        assertTrue("Returned time should be between the timestamps taken before and after the call",
                current >= before && current <= after);

        // ---------------------------------------------------------------
        // 2. Forced time – set artificialCurrentTime to a known constant value
        // ---------------------------------------------------------------
        // The class provides a public setter for the artificial time. If it does not exist,
        // we fall back to reflection (the try‑catch covers both possibilities).
        try {
            // Preferred: use the public API if present.
            policy.getClass().getMethod("setCurrentTime", long.class).invoke(policy, 123456789L);
        } catch (NoSuchMethodException e) {
            // Fallback: directly set the protected field via reflection.
            java.lang.reflect.Field field = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredField("artificialCurrentTime");
            field.setAccessible(true);
            field.setLong(policy, 123456789L);
        }

        long forced = policy.getCurrentTime();
        assertEquals("When artificialCurrentTime is set, getCurrentTime should return that value",
                123456789L, forced);
    }
}
