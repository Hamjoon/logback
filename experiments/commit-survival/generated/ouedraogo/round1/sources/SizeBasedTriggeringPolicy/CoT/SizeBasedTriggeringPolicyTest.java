package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicyTest {

    /**
     * Helper method that creates a temporary file with the exact length specified.
     */
    private File createTempFileOfSize(long sizeInBytes) throws IOException {
        File temp = File.createTempFile("sbtp-test-", ".log");
        temp.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(temp)) {
            // Write 'sizeInBytes' zero bytes.
            byte[] buffer = new byte[8192];
            long remaining = sizeInBytes;
            while (remaining > 0) {
                int toWrite = (int) Math.min(buffer.length, remaining);
                out.write(buffer, 0, toWrite);
                remaining -= toWrite;
            }
        }
        assertEquals("Temp file should have the requested size", sizeInBytes, temp.length());
        return temp;
    }

    /* -------------------------------------------------------------
     *  List of public methods in SizeBasedTriggeringPolicy
     * -------------------------------------------------------------
     *  SizeBasedTriggeringPolicy()
     *  void start()
     *  boolean isTriggeringEvent(File activeFile, E event)
     *  FileSize getMaxFileSize()
     *  void setMaxFileSize(FileSize aMaxFileSize)
     *  Duration getCheckIncrement()
     *  void setCheckIncrement(Duration checkIncrement)
     * ------------------------------------------------------------- */

    /** -------------------------------------------------------------
     *  Basic behaviour tests for the default max file size (10 MB)
     * ------------------------------------------------------------- */
    @Test
    public void testDefaultMaxFileSizeDoesNotTriggerForSmallFile() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.start(); // uses default SimpleInvocationGate

        // 1 KB file – far smaller than the default 10 MB limit.
        File tinyFile = createTempFileOfSize(1024);
        assertFalse("Policy should NOT trigger for a file far smaller than the default max size",
                policy.isTriggeringEvent(tinyFile, null));
    }

    /** -------------------------------------------------------------
     *  Verify that the getter returns the default value before any
     *  user configuration.
     * ------------------------------------------------------------- */
    @Test
    public void testGetDefaultMaxFileSize() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        FileSize max = policy.getMaxFileSize();
        assertNotNull("Default maxFileSize must not be null", max);
        assertEquals("Default max size must be 10 MB",
                SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE, max.getSize());
    }

    /** -------------------------------------------------------------
     *  Tests for explicit maxFileSize configuration.
     * ------------------------------------------------------------- */
    @Test
    public void testTriggerWhenFileSizeEqualsMax() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(new FileSize(1024L)); // 1 KB
        policy.start();

        File exactlyMax = createTempFileOfSize(1024L);
        assertTrue("Policy should trigger when file size equals maxFileSize",
                policy.isTriggeringEvent(exactlyMax, null));
    }

    @Test
    public void testTriggerWhenFileSizeGreaterThanMax() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(new FileSize(1024L)); // 1 KB
        policy.start();

        File larger = createTempFileOfSize(2048L); // 2 KB
        assertTrue("Policy should trigger when file size exceeds maxFileSize",
                policy.isTriggeringEvent(larger, null));
    }

    @Test
    public void testNoTriggerWhenFileSizeBelowMax() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(new FileSize(1024L)); // 1 KB
        policy.start();

        File smaller = createTempFileOfSize(512L); // 0.5 KB
        assertFalse("Policy should NOT trigger when file size is below maxFileSize",
                policy.isTriggeringEvent(smaller, null));
    }

    /** -------------------------------------------------------------
     *  Edge‑case: maxFileSize set to zero – any existing file should
     *  cause a trigger (including an empty file, because length >= 0).
     * ------------------------------------------------------------- */
    @Test
    public void testZeroMaxFileSizeTriggersImmediately() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(new FileSize(0L));
        policy.start();

        File empty = createTempFileOfSize(0L);
        assertTrue("With maxFileSize = 0, even an empty file must trigger", 
                policy.isTriggeringEvent(empty, null));
    }

    /** -------------------------------------------------------------
     *  Verify that start() respects a user‑supplied checkIncrement.
     *  By supplying a Duration of zero milliseconds we guarantee that
     *  the SimpleInvocationGate never blocks the call.
     * ------------------------------------------------------------- */
    @Test
    public void testStartWithZeroCheckIncrementAllowsImmediateTrigger() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(new FileSize(100L)); // tiny limit
        policy.setCheckIncrement(new Duration(0L)); // no throttling
        policy.start(); // should replace the default gate with a zero‑increment gate

        File bigFile = createTempFileOfSize(200L);
        // The gate should not block, so we expect a true result.
        assertTrue("Policy should trigger immediately when checkIncrement is zero", 
                policy.isTriggeringEvent(bigFile, null));
    }

    /** -------------------------------------------------------------
     *  Edge‑case: calling isTriggeringEvent() before start() – the
     *  policy is still a valid LifeCycle object (TriggeringPolicyBase
     *  does not enforce a started flag for isTriggeringEvent), but we
     *  verify that the default gate works.
     * ------------------------------------------------------------- */
    @Test
    public void testIsTriggeringEventWithoutExplicitStart() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // No explicit start() – the base class constructor leaves the gate at its default.

        policy.setMaxFileSize(new FileSize(10L));
        File tiny = createTempFileOfSize(5L);
        // With default gate (no throttling) the size check is evaluated.
        assertFalse(policy.isTriggeringEvent(tiny, null));
    }

    /** -------------------------------------------------------------
     *  Edge‑case: setMaxFileSize(null) – later invocation should throw
     *  a NullPointerException when the policy attempts to dereference
     *  the null field.
     * ------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testNullMaxFileSizeLeadsToNPE() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(null); // illegal but allowed by the setter
        policy.start();

        File anyFile = createTempFileOfSize(1L);
        // The call must attempt to read maxFileSize.getSize() and thus NPE.
        policy.isTriggeringEvent(anyFile, null);
    }

    /** -------------------------------------------------------------
     *  Edge‑case: passing a null File argument – the implementation
     *  uses activeFile.length() which will throw NPE. The test asserts
     *  that the exception propagates.
     * ------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testNullFileArgumentThrowsNPE() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.start();
        policy.isTriggeringEvent(null, null);
    }

    /** -------------------------------------------------------------
     *  Verify getter/setter symmetry for checkIncrement.
     * ------------------------------------------------------------- */
    @Test
    public void testSetAndGetCheckIncrement() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        Duration d = Duration.buildBySeconds(5.0);
        policy.setCheckIncrement(d);
        assertSame("Getter should return the same instance set via setter", d, policy.getCheckIncrement());
    }

    /** -------------------------------------------------------------
     *  Verify getter/setter symmetry for maxFileSize.
     * ------------------------------------------------------------- */
    @Test
    public void testSetAndGetMaxFileSize() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        FileSize fs = new FileSize(12345L);
        policy.setMaxFileSize(fs);
        assertSame("Getter should return the same FileSize instance set via setter", fs, policy.getMaxFileSize());
    }
}
