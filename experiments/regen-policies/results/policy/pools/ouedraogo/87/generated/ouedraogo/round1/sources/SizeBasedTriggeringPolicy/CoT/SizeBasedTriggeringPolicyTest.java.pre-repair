package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicyTest {

    private SizeBasedTriggeringPolicy<Object> policy;
    private File tempFile;

    /*** Helper to create a file of exactly *size* bytes ***/
    private File createTempFileWithSize(long size) throws IOException {
        File f = File.createTempFile("sbtp-test-", ".log");
        try (FileOutputStream out = new FileOutputStream(f)) {
            // write *size* zero‑bytes
            byte[] buffer = new byte[8192];
            long remaining = size;
            while (remaining > 0) {
                int toWrite = (int) Math.min(buffer.length, remaining);
                out.write(buffer, 0, toWrite);
                remaining -= toWrite;
            }
        }
        return f;
    }

    @Before
    public void setUp() throws Exception {
        policy = new SizeBasedTriggeringPolicy<>();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /*** 1. Public API extraction ***/
    // Constructor: SizeBasedTriggeringPolicy()
    // void start()
    // boolean isTriggeringEvent(File activeFile, Object event)
    // FileSize getMaxFileSize()
    // void setMaxFileSize(FileSize aMaxFileSize)
    // Duration getCheckIncrement()
    // void setCheckIncrement(Duration checkIncrement)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testDefaultMaxFileSizeIs10MB() {
        // DEFAULT_MAX_FILE_SIZE = 10 * 1024 * 1024
        assertEquals(10L * 1024 * 1024, policy.getMaxFileSize().getSize());
    }

    @Test
    public void testIsTriggeringEventReturnsFalseWhenFileSmallerThanMax() throws Exception {
        // set a tiny max size (e.g., 1 KB)
        policy.setMaxFileSize(new FileSize(1024));
        policy.start(); // ensure policy is started

        // create a file of 512 bytes (smaller than 1 KB)
        tempFile = createTempFileWithSize(512);
        assertFalse(policy.isTriggeringEvent(tempFile, new Object()));
    }

    @Test
    public void testIsTriggeringEventReturnsTrueWhenFileEqualsMaxSize() throws Exception {
        policy.setMaxFileSize(new FileSize(2048)); // 2 KB
        policy.start();

        tempFile = createTempFileWithSize(2048); // exactly the limit
        assertTrue(policy.isTriggeringEvent(tempFile, new Object()));
    }

    @Test
    public void testIsTriggeringEventReturnsTrueWhenFileLargerThanMaxSize() throws Exception {
        policy.setMaxFileSize(new FileSize(4096)); // 4 KB
        policy.start();

        tempFile = createTempFileWithSize(8192); // 8 KB > 4 KB
        assertTrue(policy.isTriggeringEvent(tempFile, new Object()));
    }

    @Test
    public void testZeroMaxFileSizeAlwaysTriggers() throws Exception {
        policy.setMaxFileSize(new FileSize(0));
        policy.start();

        // even an empty file should trigger because 0 >= 0
        tempFile = createTempFileWithSize(0);
        assertTrue(policy.isTriggeringEvent(tempFile, new Object()));
    }

    /*** 3. Edge‑case & exception handling ***/

    @Test(expected = NullPointerException.class)
    public void testIsTriggeringEventWithNullFileThrowsNPE() {
        policy.start();
        // Passing null should cause a NullPointerException when .length() is invoked
        policy.isTriggeringEvent(null, new Object());
    }

    @Test(expected = NullPointerException.class)
    public void testIsTriggeringEventWithNullMaxFileSizeThrowsNPE() throws Exception {
        // deliberately set maxFileSize to null
        policy.setMaxFileSize(null);
        policy.start();

        tempFile = createTempFileWithSize(10);
        // getSize() on null maxFileSize will throw NPE
        policy.isTriggeringEvent(tempFile, new Object());
    }

    @Test
    public void testSetAndGetCheckIncrement() {
        Duration inc = Duration.buildBySeconds(2);
        policy.setCheckIncrement(inc);
        assertEquals(inc, policy.getCheckIncrement());
    }

    /*** 4. InvocationGate behaviour when a check increment is supplied ***/

    @Test
    public void testCheckIncrementCausesSecondCallToBeSkippedWhenTooSoon() throws Exception {
        // Use a relatively large increment so that two back‑to‑back calls are within the “too soon” window
        Duration increment = Duration.buildByMilliseconds(500);
        policy.setCheckIncrement(increment);
        policy.setMaxFileSize(new FileSize(1)); // any size >0 will trigger
        policy.start();

        tempFile = createTempFileWithSize(10); // definitely larger than 1 byte

        // First call – gate has not been triggered yet, should return true
        boolean first = policy.isTriggeringEvent(tempFile, new Object());
        assertTrue("First invocation should trigger", first);

        // Immediately invoke again – because the increment (500 ms) has not elapsed,
        // the SimpleInvocationGate should consider it “too soon” and return false
        boolean second = policy.isTriggeringEvent(tempFile, new Object());
        assertFalse("Second invocation should be skipped due to check increment", second);
    }

    @Test
    public void testCheckIncrementAllowsTriggerAfterDelay() throws Exception {
        Duration increment = Duration.buildByMilliseconds(200);
        policy.setCheckIncrement(increment);
        policy.setMaxFileSize(new FileSize(1));
        policy.start();

        tempFile = createTempFileWithSize(10);

        // First call – should trigger
        assertTrue(policy.isTriggeringEvent(tempFile, new Object()));

        // Wait longer than the increment
        Thread.sleep(250);

        // Second call – now enough time has passed, should trigger again
        assertTrue(policy.isTriggeringEvent(tempFile, new Object()));
    }

    /*** 5. Verify that start() does not throw and policy becomes started ***/

    @Test
    public void testStartSetsPolicyToStarted() {
        assertFalse(policy.isStarted());
        policy.start();
        assertTrue(policy.isStarted());
    }

    /*** 6. Verify that getMaxFileSize returns the same instance set via setter ***/

    @Test
    public void testGetAndSetMaxFileSizeReferenceEquality() {
        FileSize custom = new FileSize(12345);
        policy.setMaxFileSize(custom);
        assertSame("Getter should return the exact instance supplied to setter", custom, policy.getMaxFileSize());
    }
}
