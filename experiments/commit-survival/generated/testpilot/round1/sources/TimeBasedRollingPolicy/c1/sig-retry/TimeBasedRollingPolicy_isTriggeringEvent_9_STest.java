package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@link TimeBasedRollingPolicy#isTriggeringEvent(File, Object)} method.
 * The test manipulates the private {@code nextCheck} field via reflection to
 * simulate both a past and a future roll‑over time.
 *
 * The original test failed because the {@code nextCheck} field is declared in a
 * superclass of {@link TimeBasedRollingPolicy}.  The helper method below now
 * walks the class hierarchy to locate the field, making the test robust against
 * internal refactorings.
 */
public class TimeBasedRollingPolicy_isTriggeringEvent_9_STest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // -----------------------------------------------------------------
        // 1) Prepare a temporary file that will act as the active log file.
        // -----------------------------------------------------------------
        File activeFile = File.createTempFile("logback-test", ".log");
        activeFile.deleteOnExit();

        // -----------------------------------------------------------------
        // 2) Create and start a TimeBasedRollingPolicy instance.
        //    Minimal configuration is sufficient for the test.
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        Context ctx = new ContextBase();
        policy.setContext(ctx);
        // a simple pattern – the actual pattern does not matter for this test
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.gz");
        policy.start();

        // -----------------------------------------------------------------
        // 3) Simulate a situation where the next scheduled roll‑over time
        //    is already in the past – the method should return true.
        // -----------------------------------------------------------------
        setNextCheck(policy, System.currentTimeMillis() - 1_000L); // 1 second ago
        boolean shouldTrigger = policy.isTriggeringEvent(activeFile, null);
        assertTrue("Policy should trigger when nextCheck is in the past", shouldTrigger);

        // -----------------------------------------------------------------
        // 4) Simulate a situation where the next scheduled roll‑over time
        //    is still in the future – the method should return false.
        // -----------------------------------------------------------------
        setNextCheck(policy, System.currentTimeMillis() + 60_000L); // 1 minute ahead
        boolean shouldNotTrigger = policy.isTriggeringEvent(activeFile, null);
        assertFalse("Policy should not trigger when nextCheck is in the future", shouldNotTrigger);
    }

    /**
     * Uses reflection to set the private {@code nextCheck} field of
     * {@link TimeBasedRollingPolicy}. The field may be declared in a superclass,
     * therefore the method walks the class hierarchy until it finds the field.
     *
     * @param policy the policy instance whose field is to be modified
     * @param value  the timestamp (in ms) to set
     * @throws Exception if reflection fails
     */
    private static void setNextCheck(TimeBasedRollingPolicy<?> policy, long value) throws Exception {
        Class<?> clazz = policy.getClass();
        Field nextCheckField = null;

        // Walk up the hierarchy looking for the field named "nextCheck"
        while (clazz != null) {
            try {
                nextCheckField = clazz.getDeclaredField("nextCheck");
                break; // found
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }

        if (nextCheckField == null) {
            throw new NoSuchFieldException("Field 'nextCheck' not found in class hierarchy of " + policy.getClass());
        }

        nextCheckField.setAccessible(true);
        nextCheckField.setLong(policy, value);
    }
}
