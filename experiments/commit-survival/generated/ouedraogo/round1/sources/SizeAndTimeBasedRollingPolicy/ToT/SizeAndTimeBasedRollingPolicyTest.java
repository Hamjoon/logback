package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP.Usage;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicyTest {

    /** Helper to read a private or protected field via reflection. */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /** Helper to set a private or protected field via reflection. */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testStartWithoutMaxFileSize() throws Exception {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        // Do NOT set maxFileSize – it stays null.
        policy.start();

        // Policy must NOT be marked as started.
        assertFalse("Policy should not be started when maxFileSize is null", policy.isStarted());

        // The triggering policy should still be null because start aborted early.
        Object triggeringPolicy = getField(policy, "timeBasedFileNamingAndTriggeringPolicy");
        assertNull("Triggering policy must remain null when start aborts", triggeringPolicy);
    }

    @Test
    public void testStartWithMaxFileSizeAndInvalidTotalSizeCap() throws Exception {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        // Set a max file size of 2 KB.
        policy.setMaxFileSize(FileSize.valueOf("2KB"));

        // Set a total size cap that is smaller than maxFileSize (1 KB) – this should cause an error.
        policy.setTotalSizeCap(FileSize.valueOf("1KB"));

        policy.start();

        // Because totalSizeCap is smaller than maxFileSize, the policy must not be started.
        assertFalse("Policy should not be started when totalSizeCap < maxFileSize", policy.isStarted());

        // Triggering policy must still be null.
        Object triggeringPolicy = getField(policy, "timeBasedFileNamingAndTriggeringPolicy");
        assertNull("Triggering policy must remain null on invalid totalSizeCap", triggeringPolicy);
    }

    @Test
    public void testStartWithValidConfiguration() throws Exception {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        // Valid max file size (5 MB)
        FileSize maxSize = FileSize.valueOf("5MB");
        policy.setMaxFileSize(maxSize);

        // totalSizeCap >= maxFileSize (10 MB) – makes the size check pass.
        policy.setTotalSizeCap(FileSize.valueOf("10MB"));

        policy.start();

        // Policy should be started.
        assertTrue("Policy should be started with valid configuration", policy.isStarted());

        // The triggering policy must be an instance of SizeAndTimeBasedFNATP.
        Object triggeringPolicy = getField(policy, "timeBasedFileNamingAndTriggeringPolicy");
        assertNotNull("Triggering policy must be set after successful start", triggeringPolicy);
        assertTrue("Triggering policy must be SizeAndTimeBasedFNATP",
                triggeringPolicy instanceof SizeAndTimeBasedFNATP);

        // Verify that the SizeAndTimeBasedFNATP has the same maxFileSize we supplied.
        Object fnatpMaxSize = getField(triggeringPolicy, "maxFileSize");
        assertEquals("SizeAndTimeBasedFNATP must receive the configured maxFileSize",
                maxSize, fnatpMaxSize);
    }

    @Test
    public void testSetMaxFileSizeUpdatesField() throws Exception {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        // Initially the field should be null.
        assertNull("maxFileSize should be null before setting", getField(policy, "maxFileSize"));

        // Set a new max file size.
        FileSize size = FileSize.valueOf("123KB");
        policy.setMaxFileSize(size);

        // Verify the internal field is updated.
        assertEquals("maxFileSize field must reflect the value set via setter",
                size, getField(policy, "maxFileSize"));
    }

    @Test
    public void testToStringContainsClassNameAndHashCode() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        String s = policy.toString();

        // Expected pattern: "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@<hash>"
        assertTrue("toString must start with class identifier",
                s.startsWith("c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@"));

        // The part after '@' should be the object's hash code in decimal.
        String hashPart = s.substring(s.indexOf('@') + 1);
        int hash = Integer.parseInt(hashPart);
        assertEquals("Hash code in toString must match object's hashCode()", policy.hashCode(), hash);
    }

    @Test
    public void testStartWithZeroMaxFileSizeIsAllowed() throws Exception {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        // Zero size is technically allowed – it should not cause an error.
        policy.setMaxFileSize(new FileSize(0L));

        // No totalSizeCap set, so the size check is bypassed (unbounded).
        policy.start();

        assertTrue("Policy should start even when maxFileSize is zero", policy.isStarted());

        // Verify the triggering policy received the zero size.
        Object triggeringPolicy = getField(policy, "timeBasedFileNamingAndTriggeringPolicy");
        assertNotNull(triggeringPolicy);
        Object fnatpMaxSize = getField(triggeringPolicy, "maxFileSize");
        assertEquals("Zero maxFileSize must be propagated", new FileSize(0L), fnatpMaxSize);
    }
}
