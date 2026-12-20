package ch.qos.logback.core.rolling;
import ch.qos.logback.core.util.InvocationGate;


import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicyTest<E> {

    private SizeBasedTriggeringPolicy<E> policy;
    private File tempFile;

    /*** --------------------------------------------------------------------
     *  Helper that creates a temporary file of the exact size (in bytes)
     *  -----------------------------------------------------------------*/
    private File createTempFileOfSize(long sizeInBytes) throws IOException {
        File f = File.createTempFile("sbtp-test-", ".log");
        f.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(f)) {
            // write `sizeInBytes` zero bytes
            byte[] buffer = new byte[8192];
            long remaining = sizeInBytes;
            while (remaining > 0) {
                int toWrite = (int) Math.min(buffer.length, remaining);
                out.write(buffer, 0, toWrite);
                remaining -= toWrite;
            }
        }
        return f;
    }

    @Before
    public void setUp() {
        policy = new SizeBasedTriggeringPolicy<>();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /*** --------------------------------------------------------------------
     *  1. Constructor – basic sanity
     *  -----------------------------------------------------------------*/
    @Test
    public void testConstructorDoesNotThrow() {
        new SizeBasedTriggeringPolicy<>();
    }

    /*** --------------------------------------------------------------------
     *  2. start() – policy should become started
     *  -----------------------------------------------------------------*/
    @Test
    public void testStart() {
        assertFalse(policy.isStarted());
        policy.start();
        assertTrue(policy.isStarted());
    }

    /*** --------------------------------------------------------------------
     *  3. isTriggeringEvent – file smaller than default max (10 MB) → false
     *  -----------------------------------------------------------------*/
    @Test
    public void testIsTriggeringEventWhenFileSmallerThanDefault() throws IOException {
        // 1 KB < default 10 MB
        tempFile = createTempFileOfSize(1024);
        policy.start();
        assertFalse(policy.isTriggeringEvent(tempFile, null));
    }

    /*** --------------------------------------------------------------------
     *  4. getMaxFileSize – default value
     *  -----------------------------------------------------------------*/
    @Test
    public void testGetDefaultMaxFileSize() {
        FileSize defaultSize = policy.getMaxFileSize();
        assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE, defaultSize.getSize());
    }

    /*** --------------------------------------------------------------------
     *  5. setMaxFileSize – custom size reflected by getter
     *  -----------------------------------------------------------------*/
    @Test
    public void testSetAndGetMaxFileSize() {
        FileSize newSize = new FileSize(5 * 1024); // 5 KB
        policy.setMaxFileSize(newSize);
        assertEquals(5 * 1024, policy.getMaxFileSize().getSize());
    }

    /*** --------------------------------------------------------------------
     *  6. setCheckIncrement / getCheckIncrement – round‑trip
     *  -----------------------------------------------------------------*/
    @Test
    public void testSetAndGetCheckIncrement() {
        Duration d = Duration.buildBySeconds(2);
        policy.setCheckIncrement(d);
        assertEquals(d, policy.getCheckIncrement());
    }

    /*** --------------------------------------------------------------------
     *  7. isTriggeringEvent – file size exactly equal to max → true
     *  -----------------------------------------------------------------*/
    @Test
    public void testTriggerWhenFileSizeEqualsMax() throws IOException {
        FileSize max = new FileSize(2048); // 2 KB
        policy.setMaxFileSize(max);
        tempFile = createTempFileOfSize(2048);
        policy.start();
        assertTrue(policy.isTriggeringEvent(tempFile, null));
    }

    /*** --------------------------------------------------------------------
     *  8. isTriggeringEvent – file larger than max → true
     *  -----------------------------------------------------------------*/
    @Test
    public void testTriggerWhenFileSizeGreaterThanMax() throws IOException {
        FileSize max = new FileSize(4096); // 4 KB
        policy.setMaxFileSize(max);
        tempFile = createTempFileOfSize(5000); // >4 KB
        policy.start();
        assertTrue(policy.isTriggeringEvent(tempFile, null));
    }

    /*** --------------------------------------------------------------------
     *  9. isTriggeringEvent – null File argument → NPE
     *  -----------------------------------------------------------------*/
    @Test(expected = NullPointerException.class)
    public void testIsTriggeringEventWithNullFile() {
        policy.start();
        policy.isTriggeringEvent(null, null);
    }

    /*** --------------------------------------------------------------------
     * 10. isTriggeringEvent – null event argument (should be harmless)
     *  -----------------------------------------------------------------*/
    @Test
    public void testIsTriggeringEventWithNullEvent() throws IOException {
        tempFile = createTempFileOfSize(0);
        policy.start();
        // No exception should be thrown; result depends only on file size
        assertFalse(policy.isTriggeringEvent(tempFile, null));
    }

    /*** --------------------------------------------------------------------
     * 11. isTriggeringEvent – file does not exist → length 0 → false
     *  -----------------------------------------------------------------*/
    @Test
    public void testIsTriggeringEventWithNonExistingFile() {
        File nonExisting = new File("nonexistent-" + System.nanoTime() + ".log");
        assertFalse(nonExisting.exists());
        policy.start();
        assertFalse(policy.isTriggeringEvent(nonExisting, null));
    }

    /*** --------------------------------------------------------------------
     * 12. setMaxFileSize(null) followed by isTriggeringEvent → NPE
     *  -----------------------------------------------------------------*/
    @Test(expected = NullPointerException.class)
    public void testSetMaxFileSizeToNullThenTrigger() throws IOException {
        policy.setMaxFileSize(null);
        tempFile = createTempFileOfSize(1);
        policy.start();
        policy.isTriggeringEvent(tempFile, null);
    }

    /*** --------------------------------------------------------------------
     * 13. InvocationGate behaviour – small increment (0 ms) ⇒ no gating
     *  -----------------------------------------------------------------*/
    @Test
    public void testInvocationGateWithZeroIncrement() throws IOException {
        // 0 ms increment means the gate never says “too soon”
        policy.setCheckIncrement(Duration.buildByMilliseconds(0));
        policy.start();

        // Use reflection to ensure the gate is a SimpleInvocationGate
        InvocationGate gate = getInvocationGateViaReflection(policy);
        assertTrue(gate instanceof SimpleInvocationGate);

        // File larger than max to guarantee logical true
        policy.setMaxFileSize(new FileSize(1)); // 1 byte
        tempFile = createTempFileOfSize(10);
        // First call
        assertTrue(policy.isTriggeringEvent(tempFile, null));
        // Second call immediately after – should still be true because increment is 0
        assertTrue(policy.isTriggeringEvent(tempFile, null));
    }

    /*** --------------------------------------------------------------------
     * 14. InvocationGate behaviour – large increment (1 hour) ⇒ second call blocked
     *  -----------------------------------------------------------------*/
    @Test
    public void testInvocationGateWithLargeIncrementBlocksSecondCall() throws IOException {
        // 1 hour increment
        policy.setCheckIncrement(Duration.buildByHours(1));
        policy.start();

        // Verify gate type
        InvocationGate gate = getInvocationGateViaReflection(policy);
        assertTrue(gate instanceof SimpleInvocationGate);

        // Make the file oversized so logical result would be true
        policy.setMaxFileSize(new FileSize(1)); // 1 byte
        tempFile = createTempFileOfSize(10);
        // First call – allowed
        assertTrue(policy.isTriggeringEvent(tempFile, null));
        // Second call immediately – gate should say “too soon”, therefore false
        assertFalse(policy.isTriggeringEvent(tempFile, null));
    }

    /*** --------------------------------------------------------------------
     *  Utility – obtain the private `invocationGate` field via reflection.
     *  -----------------------------------------------------------------*/
    private InvocationGate getInvocationGateViaReflection(SizeBasedTriggeringPolicy<E> p) {
        try {
            Field f = SizeBasedTriggeringPolicy.class.getDeclaredField("invocationGate");
            f.setAccessible(true);
            return (InvocationGate) f.get(p);
        } catch (Exception e) {
            throw new RuntimeException("Reflection failed", e);
        }
    }
}
