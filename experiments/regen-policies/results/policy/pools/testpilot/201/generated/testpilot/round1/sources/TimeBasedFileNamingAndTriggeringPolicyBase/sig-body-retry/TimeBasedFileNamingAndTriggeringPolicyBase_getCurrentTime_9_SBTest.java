package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;

/**
 * Tests the {@link TimeBasedFileNamingAndTriggeringPolicyBase#getCurrentTime()} method.
 * The test verifies both the default behaviour (delegating to {@code System.currentTimeMillis()})
 * and the forced‑time behaviour (when an artificial current time is set).
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentTime_9_SBTest {

    @Test
    public void testGetCurrentTime() throws Exception {
        // Create a minimal concrete instance of the abstract base class.
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                new TimeBasedFileNamingAndTriggeringPolicyBase<Object>() {
                    // The abstract method from TriggeringPolicy must be implemented.
                    @Override
                    public boolean isTriggeringEvent(File file, Object event) {
                        // For the purpose of this test the triggering logic is irrelevant.
                        return false;
                    }
                };

        // -----------------------------------------------------------------
        // 1. Default path – artificialCurrentTime not set (should be -1)
        // -----------------------------------------------------------------
        long before = System.currentTimeMillis();
        long current = policy.getCurrentTime();
        long after = System.currentTimeMillis();

        // The returned value must be within the window delimited by the two
        // System.currentTimeMillis() calls.
        assertTrue("Current time should be between the two snapshots",
                current >= before && current <= after);

        // -----------------------------------------------------------------
        // 2. Forced path – set an artificial current time and verify it is returned.
        // -----------------------------------------------------------------
        long forcedTime = 123456789L;

        // The base class provides a public setter, but to be safe we also try
        // reflection in case the method is protected in some versions.
        try {
            // Prefer the public setter if it exists.
            policy.getClass().getMethod("setCurrentTime", long.class)
                    .invoke(policy, forcedTime);
        } catch (NoSuchMethodException nsme) {
            // Fall back to direct field manipulation.
            Field artificialField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredField("artificialCurrentTime");
            artificialField.setAccessible(true);
            artificialField.setLong(policy, forcedTime);
        }

        long forcedResult = policy.getCurrentTime();
        assertEquals("When artificialCurrentTime is set, getCurrentTime() must return it",
                forcedTime, forcedResult);
    }
}
