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

    @Before
    public void setUp() throws IOException {
        policy = new SizeBasedTriggeringPolicy<>();
        // a fresh temporary file for each test
        tempFile = File.createTempFile("sbtp-test", ".log");
        tempFile.deleteOnExit();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /**
     * Helper that creates a file of exactly {@code size} bytes.
     */
    private void fillFile(File file, long size) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file)) {
            // write zero‑bytes; the actual value does not matter
            byte[] buffer = new byte[8192];
            long remaining = size;
            while (remaining > 0) {
                int chunk = (int) Math.min(buffer.length, remaining);
                out.write(buffer, 0, chunk);
                remaining -= chunk;
            }
        }
    }

    @Test
    public void testDefaultMaxFileSize() {
        // The policy should initialise with the constant DEFAULT_MAX_FILE_SIZE
        assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE,
                policy.getMaxFileSize().getSize());
    }

    @Test
    public void testSetAndGetMaxFileSize() {
        FileSize newSize = new FileSize(5L * 1024L * 1024L); // 5 MB
        policy.setMaxFileSize(newSize);
        assertSame(newSize, policy.getMaxFileSize());
        assertEquals(5L * 1024L * 1024L, policy.getMaxFileSize().getSize());
    }

    @Test
    public void testIsTriggeringEventWhenFileBelowMax() throws IOException {
        // Create a file smaller than the default max (10 MB)
        fillFile(tempFile, SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE - 1);
        policy.start(); // ensure the policy is started
        assertFalse(policy.isTriggeringEvent(tempFile, new Object()));
    }

    @Test
    public void testIsTriggeringEventWhenFileEqualsMax() throws IOException {
        // Exactly the default max size
        fillFile(tempFile, SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE);
        policy.start();
        assertTrue(policy.isTriggeringEvent(tempFile, new Object()));
    }

    @Test
    public void testIsTriggeringEventWhenFileAboveMax() throws IOException {
        // Slightly larger than the default max size
        fillFile(tempFile, SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE + 1024);
        policy.start();
        assertTrue(policy.isTriggeringEvent(tempFile, new Object()));
    }

    @Test
    public void testCheckIncrementAffectsInvocationGate() throws IOException {
        // Use a 1‑second increment so that two rapid calls are throttled
        Duration oneSecond = Duration.buildBySeconds(1);
        policy.setCheckIncrement(oneSecond);
        policy.start();

        // File larger than max to guarantee the size condition is true
        fillFile(tempFile, SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE + 1);
        // First call – gate should allow it
        assertTrue("first call should trigger", policy.isTriggeringEvent(tempFile, new Object()));
        // Immediate second call – gate should block it (too soon)
        assertFalse("second rapid call should be blocked by the InvocationGate",
                policy.isTriggeringEvent(tempFile, new Object()));
    }

    @Test
    public void testGetAndSetCheckIncrement() {
        Duration increment = Duration.buildByMinutes(5);
        policy.setCheckIncrement(increment);
        assertSame(increment, policy.getCheckIncrement());
    }

    @Test
    public void testStartWithoutCheckIncrementUsesDefaultGate() throws IOException {
        // No checkIncrement is set – the default SimpleInvocationGate should never block
        policy.start();

        fillFile(tempFile, SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE + 10);
        // Two back‑to‑back calls; both must return true because the default gate
        // does not impose a throttling interval.
        assertTrue(policy.isTriggeringEvent(tempFile, new Object()));
        assertTrue(policy.isTriggeringEvent(tempFile, new Object()));
    }

    @Test(expected = NullPointerException.class)
    public void testIsTriggeringEventWithNullFileThrowsNPE() {
        policy.start();
        policy.isTriggeringEvent(null, new Object());
    }
}
