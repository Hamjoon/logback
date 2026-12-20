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
        tempFile = File.createTempFile("SizeBasedTriggeringPolicyTest", ".log");
        // ensure the file is empty at start of each test
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.getChannel().truncate(0);
        }
        tempFile.deleteOnExit();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /**
     * Verify that the default max file size equals the constant defined in the class.
     */
    @Test
    public void defaultMaxFileSizeIsConstant() {
        assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE,
                policy.getMaxFileSize().getSize());
    }

    /**
     * Verify that the setter/getter for maxFileSize work correctly.
     */
    @Test
    public void setAndGetMaxFileSize() {
        FileSize newSize = new FileSize(1234L);
        policy.setMaxFileSize(newSize);
        assertSame(newSize, policy.getMaxFileSize());
        assertEquals(1234L, policy.getMaxFileSize().getSize());
    }

    /**
     * Verify that isTriggeringEvent returns false when the file size is below the
     * configured threshold.
     */
    @Test
    public void isTriggeringEventBelowThreshold() throws IOException {
        // create a file smaller than the default max size (10 MB)
        writeBytesToFile(tempFile, 1024); // 1 KB
        policy.start(); // uses default SimpleInvocationGate (no checkIncrement)
        assertFalse(policy.isTriggeringEvent(tempFile, null));
    }

    /**
     * Verify that isTriggeringEvent returns true when the file size is exactly
     * equal to the threshold.
     */
    @Test
    public void isTriggeringEventAtThreshold() throws IOException {
        long threshold = SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE;
        policy.setMaxFileSize(new FileSize(threshold));
        writeBytesToFile(tempFile, threshold);
        policy.start();
        assertTrue(policy.isTriggeringEvent(tempFile, null));
    }

    /**
     * Verify that isTriggeringEvent respects a custom maxFileSize value.
     */
    @Test
    public void isTriggeringEventRespectsCustomMaxFileSize() throws IOException {
        // set a tiny max size (5 bytes)
        policy.setMaxFileSize(new FileSize(5L));
        writeBytesToFile(tempFile, 10L); // write 10 bytes, exceeding the limit
        policy.start();
        assertTrue(policy.isTriggeringEvent(tempFile, null));
    }

    /**
     * Verify that the checkIncrement influences the InvocationGate. With a
     * non‑null increment, the first call may trigger, the immediate second call
     * should be suppressed, and after the interval has elapsed it should trigger
     * again.
     */
    @Test
    public void invocationGateHonorsCheckIncrement() throws Exception {
        // Use a zero max size so that the size condition is always true.
        policy.setMaxFileSize(new FileSize(0L));

        // Set a 1‑second increment and start the policy.
        Duration oneSecond = Duration.buildByMilliseconds(1000);
        policy.setCheckIncrement(oneSecond);
        policy.start();

        // First call – should be allowed.
        assertTrue("first call should trigger", policy.isTriggeringEvent(tempFile, null));

        // Immediate second call – should be blocked by the gate.
        assertFalse("second call should be blocked by the gate", policy.isTriggeringEvent(tempFile, null));

        // Wait longer than the increment and call again – should be allowed.
        Thread.sleep(1100);
        assertTrue("third call after sleep should trigger again", policy.isTriggeringEvent(tempFile, null));
    }

    /**
     * Verify the getter and setter for checkIncrement work as expected.
     */
    @Test
    public void setAndGetCheckIncrement() {
        Duration d = Duration.buildBySeconds(5);
        policy.setCheckIncrement(d);
        assertSame(d, policy.getCheckIncrement());
    }

    /**
     * Helper that writes exactly {@code count} zero bytes to {@code file}.
     */
    private void writeBytesToFile(File file, long count) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            byte[] buffer = new byte[1024];
            long remaining = count;
            while (remaining > 0) {
                int toWrite = (int) Math.min(buffer.length, remaining);
                fos.write(buffer, 0, toWrite);
                remaining -= toWrite;
            }
            fos.flush();
        }
    }
}
