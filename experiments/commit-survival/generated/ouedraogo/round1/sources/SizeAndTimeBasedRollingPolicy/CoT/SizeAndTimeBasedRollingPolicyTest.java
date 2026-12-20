package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SizeAndTimeBasedRollingPolicy}.
 *
 * The tests exercise:
 *   • the public API (start, setMaxFileSize, toString)
 *   • error handling when mandatory properties are missing or inconsistent
 *   • successful initialisation where the internal triggering policy is set
 *
 * No external mocking frameworks are used – only real objects provided by the
 * Logback core API (as listed in the problem statement) and Java reflection.
 */
public class SizeAndTimeBasedRollingPolicyTest {

    /** Helper to create a fresh policy instance for each test. */
    private SizeAndTimeBasedRollingPolicy<Object> createPolicy() {
        return new SizeAndTimeBasedRollingPolicy<>();
    }

    /** Use reflection to read the private field {@code maxFileSize}. */
    private FileSize getMaxFileSizeViaReflection(SizeAndTimeBasedRollingPolicy<?> policy) throws Exception {
        Field f = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
        f.setAccessible(true);
        return (FileSize) f.get(policy);
    }

    /** Use reflection to read the protected field {@code timeBasedFileNamingAndTriggeringPolicy}
     *  defined in the parent class {@link TimeBasedRollingPolicy}. */
    private TimeBasedFileNamingAndTriggeringPolicy<?> getTriggeringPolicyViaReflection(SizeAndTimeBasedRollingPolicy<?> policy) throws Exception {
        Field f = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        f.setAccessible(true);
        return (TimeBasedFileNamingAndTriggeringPolicy<?>) f.get(policy);
    }

    // -------------------------------------------------------------------------
    // 1. Basic tests for the public setter
    // -------------------------------------------------------------------------

    @Test
    public void testSetMaxFileSize_assignsValue() throws Exception {
        SizeAndTimeBasedRollingPolicy<Object> rp = createPolicy();
        FileSize fs = FileSize.valueOf("2MB");
        rp.setMaxFileSize(fs);

        FileSize internal = getMaxFileSizeViaReflection(rp);
        assertEquals("The maxFileSize field should contain the value supplied to the setter",
                     fs, internal);
    }

    // -------------------------------------------------------------------------
    // 2. toString() format test
    // -------------------------------------------------------------------------

    @Test
    public void testToString_containsClassNameAndHashCode() {
        SizeAndTimeBasedRollingPolicy<Object> rp = createPolicy();
        String s = rp.toString();

        assertTrue("toString should start with the fully‑qualified class name",
                   s.startsWith("c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@"));
        // The hash code part must be the same as Object.hashCode()
        String hashPart = s.substring(s.indexOf('@') + 1);
        assertEquals("Hash code part must match the object's hashCode()",
                     Integer.toHexString(System.identityHashCode(rp)),
                     hashPart);
    }

    // -------------------------------------------------------------------------
    // 3. start() – error when maxFileSize is not set
    // -------------------------------------------------------------------------

    @Test
    public void testStart_withoutMaxFileSize_failsToStart() {
        SizeAndTimeBasedRollingPolicy<Object> rp = createPolicy();

        // No maxFileSize is set – start should log an error and leave the policy stopped.
        rp.start();

        assertFalse("Policy must not be started when maxFileSize is missing", rp.isStarted());
    }

    // -------------------------------------------------------------------------
    // 4. start() – error when totalSizeCap < maxFileSize
    // -------------------------------------------------------------------------

    @Test
    public void testStart_totalSizeCapSmallerThanMaxFileSize_failsToStart() {
        SizeAndTimeBasedRollingPolicy<Object> rp = createPolicy();

        // Configure a valid maxFileSize
        rp.setMaxFileSize(FileSize.valueOf("10MB"));

        // Set a totalSizeCap that is *smaller* than maxFileSize.
        // The parent class provides the setter.
        rp.setTotalSizeCap(FileSize.valueOf("5MB"));

        // Invoke start – it should detect the inconsistency and refuse to start.
        rp.start();

        assertFalse("Policy must not be started when totalSizeCap < maxFileSize", rp.isStarted());
    }

    // -------------------------------------------------------------------------
    // 5. start() – successful initialisation
    // -------------------------------------------------------------------------

    @Test
    public void testStart_withValidConfiguration_startsSuccessfully() throws Exception {
        SizeAndTimeBasedRollingPolicy<Object> rp = createPolicy();

        // Proper maxFileSize
        FileSize max = FileSize.valueOf("5MB");
        rp.setMaxFileSize(max);

        // totalSizeCap large enough (or unlimited).  Use a value >= max.
        rp.setTotalSizeCap(FileSize.valueOf("20MB"));

        // Start the policy
        rp.start();

        // The policy should now be marked as started.
        assertTrue("Policy should be started when configuration is valid", rp.isStarted());

        // Verify that the internal triggering policy is a SizeAndTimeBasedFNATP instance.
        TimeBasedFileNamingAndTriggeringPolicy<?> tp = getTriggeringPolicyViaReflection(rp);
        assertNotNull("Triggering policy must be set", tp);
        assertTrue("Triggering policy must be an instance of SizeAndTimeBasedFNATP",
                   tp instanceof SizeAndTimeBasedFNATP);
    }

    // -------------------------------------------------------------------------
    // 6. Edge case – negative maxFileSize (still accepted by the code)
    // -------------------------------------------------------------------------

    @Test
    public void testStart_withNegativeMaxFileSize_startsButKeepsPolicyStarted() {
        SizeAndTimeBasedRollingPolicy<Object> rp = createPolicy();

        // Negative size – the code does not guard against it, so it should behave like any other size.
        rp.setMaxFileSize(new FileSize(-1024L));

        // Provide a totalSizeCap that is *greater* (e.g., 0) to avoid the size‑cap check.
        rp.setTotalSizeCap(new FileSize(0L));

        // Start – should succeed despite the negative size.
        rp.start();

        assertTrue("Policy should start even with a negative maxFileSize (no validation present)",
                   rp.isStarted());
    }

    // -------------------------------------------------------------------------
    // 7. Edge case – maxFileSize set to zero (borderline valid)
    // -------------------------------------------------------------------------

    @Test
    public void testStart_withZeroMaxFileSize_startsSuccessfully() {
        SizeAndTimeBasedRollingPolicy<Object> rp = createPolicy();

        rp.setMaxFileSize(new FileSize(0L));
        rp.setTotalSizeCap(new FileSize(1L)); // any positive cap

        rp.start();

        assertTrue("Policy should start when maxFileSize is zero (allowed by the code)", rp.isStarted());
    }
}
