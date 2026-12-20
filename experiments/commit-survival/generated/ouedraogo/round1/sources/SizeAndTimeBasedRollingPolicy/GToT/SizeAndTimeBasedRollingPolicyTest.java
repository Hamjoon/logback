package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP;
import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SizeAndTimeBasedRollingPolicy}.
 *
 * The suite covers:
 * <ul>
 *   <li>public API extraction</li>
 *   <li>basic functional tests for each public method</li>
 *   <li>edge‑case and error‑handling tests (missing maxFileSize, invalid totalSizeCap, etc.)</li>
 *   <li>verification of {@code toString()}</li>
 * </ul>
 *
 * No external mocking frameworks are used – only real objects from the
 * Logback API that are visible in the supplied source code.
 */
public class SizeAndTimeBasedRollingPolicyTest<E> {

    private SizeAndTimeBasedRollingPolicy<E> policy;

    @Before
    public void setUp() {
        policy = new SizeAndTimeBasedRollingPolicy<E>();
        // The parent classes do not require a concrete Context for the
        // behaviours we are testing (addInfo / addError simply ignore a null
        // context). Therefore we can work with the default instance.
    }

    /* -------------------------------------------------------------
     *  1.  PUBLIC METHOD: setMaxFileSize(FileSize)
     * ------------------------------------------------------------- */
    @Test
    public void testSetMaxFileSizeStoresValue() throws Exception {
        FileSize fs = FileSize.valueOf("10MB");
        policy.setMaxFileSize(fs);

        // The field is private; use reflection to verify the assignment.
        java.lang.reflect.Field f = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
        f.setAccessible(true);
        FileSize stored = (FileSize) f.get(policy);

        assertSame("maxFileSize should be stored unchanged", fs, stored);
    }

    /* -------------------------------------------------------------
     *  2.  PUBLIC METHOD: start()
     *
     *  a) start fails when maxFileSize is not set
     * ------------------------------------------------------------- */
    @Test
    public void testStartFailsWhenMaxFileSizeNotSet() {
        // No call to setMaxFileSize()
        policy.start();

        // The policy must not be marked as started.
        assertFalse("Policy should not be started when maxFileSize is missing", policy.isStarted());
    }

    /* -------------------------------------------------------------
     *  b) start fails when totalSizeCap < maxFileSize
     * ------------------------------------------------------------- */
    @Test
    public void testStartFailsWhenTotalSizeCapSmallerThanMaxFileSize() {
        // maxFileSize = 10 MB
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        // totalSizeCap = 5 MB  (smaller -> illegal)
        policy.setTotalSizeCap(FileSize.valueOf("5MB"));

        policy.start();

        assertFalse("Policy should not start when totalSizeCap < maxFileSize", policy.isStarted());
    }

    /* -------------------------------------------------------------
     *  c) start succeeds with a valid configuration
     * ------------------------------------------------------------- */
    @Test
    public void testStartSucceedsWithValidConfiguration() {
        // maxFileSize = 5 MB
        policy.setMaxFileSize(FileSize.valueOf("5MB"));
        // totalSizeCap = 20 MB (big enough)
        policy.setTotalSizeCap(FileSize.valueOf("20MB"));
        // a minimal file name pattern – required by the parent class
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");

        policy.start();

        assertTrue("Policy should be started with valid configuration", policy.isStarted());

        // Verify that the triggering policy installed by start() is the
        // SizeAndTimeBasedFNATP implementation.
        TimeBasedFileNamingAndTriggeringPolicy<E> tp = policy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNotNull("Triggering policy must be non‑null after start()", tp);
        assertTrue("Triggering policy must be an instance of SizeAndTimeBasedFNATP",
                tp instanceof SizeAndTimeBasedFNATP);
    }

    /* -------------------------------------------------------------
     *  3.  PUBLIC METHOD: toString()
     * ------------------------------------------------------------- */
    @Test
    public void testToStringContainsClassNameAndHashCode() {
        String s = policy.toString();

        String expectedPrefix = "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@";
        assertTrue("toString() should start with the fully‑qualified class name and '@'",
                s.startsWith(expectedPrefix));

        // The part after '@' must be the hash code in decimal.
        String hashPart = s.substring(expectedPrefix.length());
        try {
            int hash = Integer.parseInt(hashPart);
            assertEquals("Hash code reported by toString() must match Object.hashCode()",
                    policy.hashCode(), hash);
        } catch (NumberFormatException e) {
            fail("Hash part of toString() is not a valid integer: " + hashPart);
        }
    }

    /* -------------------------------------------------------------
     *  4.  EDGE CASE: setMaxFileSize(null)
     *
     *  The class does not guard against a null argument; the subsequent
     *  start() call must therefore behave as if the property were missing.
     * ------------------------------------------------------------- */
    @Test
    public void testSetMaxFileSizeWithNullAndStart() {
        policy.setMaxFileSize(null); // explicit null
        policy.start();

        assertFalse("Policy must not start when maxFileSize is explicitly set to null", policy.isStarted());
    }
}
