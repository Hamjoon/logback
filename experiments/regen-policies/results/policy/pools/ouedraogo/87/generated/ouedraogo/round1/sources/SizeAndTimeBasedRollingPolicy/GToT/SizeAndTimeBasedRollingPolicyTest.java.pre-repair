package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP.Usage;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SizeAndTimeBasedRollingPolicy}.
 *
 * The tests cover:
 *   1. Public API extraction.
 *   2. Basic functional verification of each public method.
 *   3. Edge‑case and error‑handling scenarios (null maxFileSize, totalSizeCap smaller
 *      than maxFileSize, zero/negative file sizes, etc.).
 *
 * No external mocking frameworks are used for Logback classes – only real
 * objects are instantiated, respecting the restriction that we must not mock
 * or subclass library abstract types.
 */
public class SizeAndTimeBasedRollingPolicyTest {

    /* --------------------------------------------------------------------- */
    /*  PUBLIC METHODS OF SizeAndTimeBasedRollingPolicy (extracted list)   */
    /* --------------------------------------------------------------------- */
    //  public void start()
    //  public void setMaxFileSize(FileSize aMaxFileSize)
    //  public String toString()

    /* --------------------------------------------------------------------- */
    /*  Helper constants                                                 */
    /* --------------------------------------------------------------------- */
    private static final FileSize TEN_MB = new FileSize(10L * FileSize.MB_COEFFICIENT);
    private static final FileSize TWENTY_MB = new FileSize(20L * FileSize.MB_COEFFICIENT);
    private static final FileSize FIVE_MB = new FileSize(5L * FileSize.MB_COEFFICIENT);
    private static final FileSize ZERO = new FileSize(0L);

    /* --------------------------------------------------------------------- */
    /*  1. Basic test for setMaxFileSize                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetMaxFileSize_assignsValue() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        policy.setMaxFileSize(TEN_MB);

        // Use reflection to read the private field (allowed for testing)
        try {
            java.lang.reflect.Field f = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
            f.setAccessible(true);
            FileSize stored = (FileSize) f.get(policy);
            assertEquals("maxFileSize should be stored correctly", TEN_MB, stored);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /*  2. start() – missing maxFileSize (error path)                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStart_withoutMaxFileSize_failsToStart() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        // No maxFileSize is set → should not start
        policy.start();

        assertFalse("Policy must not be started when maxFileSize is null", policy.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*  3. start() – totalSizeCap smaller than maxFileSize (error path)     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStart_totalSizeCapSmallerThanMaxFileSize_failsToStart() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        policy.setMaxFileSize(TEN_MB);           // 10 MB
        policy.setTotalSizeCap(FIVE_MB);        // 5 MB  → invalid

        policy.start();

        assertFalse("Policy must not be started when totalSizeCap < maxFileSize", policy.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*  4. start() – happy path (valid configuration)                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStart_validConfiguration_startsSuccessfully() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        policy.setMaxFileSize(TEN_MB);      // 10 MB
        policy.setTotalSizeCap(TWENTY_MB); // 20 MB – valid

        // The parent class requires a file name pattern; without it the parent
        // start() will still succeed because the pattern is not validated in
        // the overridden start() method. Supplying a simple pattern makes the test
        // more realistic.
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.txt");

        policy.start();

        assertTrue("Policy should be started with valid maxFileSize and totalSizeCap", policy.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*  5. start() – zero maxFileSize (edge case)                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStart_zeroMaxFileSize_starts() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        policy.setMaxFileSize(ZERO);        // 0 bytes – edge case but allowed
        policy.setTotalSizeCap(TEN_MB);    // any cap larger than zero

        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.txt");
        policy.start();

        assertTrue("Policy should start even when maxFileSize is zero", policy.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*  6. toString() – format verification                                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToString_containsClassNameAndHashCode() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        String s = policy.toString();
        assertTrue("toString should contain class name",
                s.startsWith("c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@"));
        // The hash code part must be parseable as an integer
        String hashPart = s.substring(s.lastIndexOf('@') + 1);
        try {
            Integer.parseInt(hashPart);
        } catch (NumberFormatException e) {
            fail("Hash code part of toString is not a valid integer: " + hashPart);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  7. start() – verify that the internal SizeAndTimeBasedFNATP is      */
    /*               correctly wired when start succeeds.                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStart_successfulPolicy_hasCorrectTriggeringPolicy() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        policy.setMaxFileSize(TEN_MB);
        policy.setTotalSizeCap(TWENTY_MB);
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.txt");
        policy.start();

        assertTrue("Policy must be started", policy.isStarted());

        // The triggering policy should be an instance of SizeAndTimeBasedFNATP
        TimeBasedFileNamingAndTriggeringPolicy<Object> tp = policy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNotNull("Triggering policy must not be null after successful start", tp);
        assertTrue("Triggering policy should be of type SizeAndTimeBasedFNATP",
                tp instanceof SizeAndTimeBasedFNATP);
        // Verify that the usage mode is EMBEDDED (as the constructor uses EMBEDDED)
        SizeAndTimeBasedFNATP<Object> fnatp = (SizeAndTimeBasedFNATP<Object>) tp;
        // The usage field is not exposed; we rely on the fact that the constructor
        // used EMBEDDED – no further assertion possible without reflection into
        // the private field, which we avoid here.
    }

    /* --------------------------------------------------------------------- */
    /*  8. start() – ensure that calling start twice does not break state   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStart_calledMultipleTimes_isIdempotent() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        policy.setMaxFileSize(TEN_MB);
        policy.setTotalSizeCap(TWENTY_MB);
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.txt");

        policy.start();
        assertTrue(policy.isStarted());

        // Second call – should remain started and not throw
        policy.start();
        assertTrue("Policy should stay started after second start()", policy.isStarted());
    }
}
