package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP.Usage;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicyTest {

    /* --------------------------------------------------------------------- *
     * Helper methods
     * --------------------------------------------------------------------- */

    /**
     * Retrieves the value of a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Sets a required minimal configuration that the parent {@link TimeBasedRollingPolicy}
     * expects before it can start successfully.  The real Logback implementation
     * requires a non‑null file name pattern; a simple placeholder is sufficient for
     * our unit‑test purposes.
     */
    private static void configureForStart(TimeBasedRollingPolicy<?> policy) {
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.log");
    }

    /* --------------------------------------------------------------------- *
     * 1.  start() – missing maxFileSize
     * --------------------------------------------------------------------- */

    @Test
    public void start_withoutMaxFileSize_shouldNotStartAndLeavePolicyNull() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        // minimal configuration required by the superclass
        configureForStart(policy);

        // No maxFileSize is set → start must fail
        policy.start();

        assertFalse("Policy must not be marked as started when maxFileSize is missing",
                policy.isStarted());
        assertNull("timeBasedFileNamingAndTriggeringPolicy must stay null on error",
                policy.getTimeBasedFileNamingAndTriggeringPolicy());
    }

    /* --------------------------------------------------------------------- *
     * 2.  start() – totalSizeCap smaller than maxFileSize
     * --------------------------------------------------------------------- */

    @Test
    public void start_withTooSmallTotalSizeCap_shouldNotStartAndLeavePolicyNull() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        configureForStart(policy);
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        policy.setTotalSizeCap(FileSize.valueOf("5MB"));   // deliberately too small

        policy.start();

        assertFalse("Policy must not be started when totalSizeCap < maxFileSize",
                policy.isStarted());
        assertNull("timeBasedFileNamingAndTriggeringPolicy must stay null on error",
                policy.getTimeBasedFileNamingAndTriggeringPolicy());
    }

    /* --------------------------------------------------------------------- *
     * 3.  start() – happy path
     * --------------------------------------------------------------------- */

    @Test
    public void start_withValidConfiguration_shouldStartAndInstallSizeAndTimePolicy()
            throws Exception {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        configureForStart(policy);
        FileSize maxSize = FileSize.valueOf("10MB");
        policy.setMaxFileSize(maxSize);
        policy.setTotalSizeCap(FileSize.valueOf("20MB")); // big enough

        policy.start();

        assertTrue("Policy should be started when configuration is correct", policy.isStarted());

        // The triggering policy must be an instance of SizeAndTimeBasedFNATP
        assertNotNull("Triggering policy must be set", policy.getTimeBasedFileNamingAndTriggeringPolicy());
        assertTrue("Triggering policy must be a SizeAndTimeBasedFNATP",
                policy.getTimeBasedFileNamingAndTriggeringPolicy() instanceof SizeAndTimeBasedFNATP);

        // Verify that the FNATP received the maxFileSize we supplied
        SizeAndTimeBasedFNATP<?> fnatp = (SizeAndTimeBasedFNATP<?>) policy.getTimeBasedFileNamingAndTriggeringPolicy();

        // The FNATP implementation stores the size in a private field named "maxFileSize".
        // Use reflection to read it.
        Object innerMaxSize = getPrivateField(fnatp, "maxFileSize");
        assertNotNull("FNATP's maxFileSize field must be non‑null after start()", innerMaxSize);
        assertEquals("FNATP must contain the same maxFileSize we configured",
                maxSize, innerMaxSize);
    }

    /* --------------------------------------------------------------------- *
     * 4.  setMaxFileSize() – simple setter verification
     * --------------------------------------------------------------------- */

    @Test
    public void setMaxFileSize_shouldUpdatePrivateField() throws Exception {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        FileSize size = FileSize.valueOf("1MB");
        policy.setMaxFileSize(size);

        // read the private field directly via reflection
        Object fieldValue = getPrivateField(policy, "maxFileSize");
        assertEquals("The private maxFileSize field must reflect the value passed to setMaxFileSize",
                size, fieldValue);
    }

    /* --------------------------------------------------------------------- *
     * 5.  toString() – format verification
     * --------------------------------------------------------------------- */

    @Test
    public void toString_shouldContainClassNameAndHashCode() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        String txt = policy.toString();

        assertTrue("toString must start with the fully‑qualified class name",
                txt.startsWith("c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@"));

        String afterAt = txt.substring(txt.indexOf('@') + 1);
        assertEquals("The part after '@' must be the object's hashCode",
                Integer.toString(policy.hashCode()), afterAt);
    }
}
