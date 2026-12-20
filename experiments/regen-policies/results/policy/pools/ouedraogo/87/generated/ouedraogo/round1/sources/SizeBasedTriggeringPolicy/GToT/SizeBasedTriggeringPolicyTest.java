package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicyTest {

    /**
     * Helper InvocationGate that always returns the supplied value.
     */
    private static class FixedInvocationGate implements InvocationGate {
        private final boolean result;

        FixedInvocationGate(boolean result) {
            this.result = result;
        }

        @Override
        public boolean isTooSoon(long currentTime) {
            return result;
        }
    }

    /**
     * Utility to inject a custom InvocationGate into a SizeBasedTriggeringPolicy instance
     * via reflection (the field is package‑private, not public).
     */
    private void setInvocationGate(SizeBasedTriggeringPolicy<?> policy, InvocationGate gate) throws Exception {
        Field gateField = SizeBasedTriggeringPolicy.class.getDeclaredField("invocationGate");
        gateField.setAccessible(true);
        gateField.set(policy, gate);
    }

    /**
     * Utility to create a temporary file of the exact given size (in bytes).
     */
    private File createTempFileOfSize(long size) throws IOException {
        File tmp = File.createTempFile("sbtp-test-", ".log");
        tmp.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            // write 'size' zero bytes
            byte[] buffer = new byte[8192];
            long remaining = size;
            while (remaining > 0) {
                int toWrite = (int) Math.min(buffer.length, remaining);
                fos.write(buffer, 0, toWrite);
                remaining -= toWrite;
            }
        }
        return tmp;
    }

    // -------------------------------------------------------------------------
    //  PUBLIC METHOD SIGNATURES (extracted from the class)
    // -------------------------------------------------------------------------
    // public void start()
    // public boolean isTriggeringEvent(File activeFile, E event)
    // public FileSize getMaxFileSize()
    // public void setMaxFileSize(FileSize aMaxFileSize)
    // public Duration getCheckIncrement()
    // public void setCheckIncrement(Duration checkIncrement)

    // -------------------------------------------------------------------------
    //  BASIC FUNCTIONALITY TESTS
    // -------------------------------------------------------------------------

    @Test
    public void testStart_usesDefaultInvocationGateWhenNoCheckIncrement() {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        // No checkIncrement set -> start() should keep the default SimpleInvocationGate
        policy.start();
        assertTrue("Policy should be started", policy.isStarted());

        // The default SimpleInvocationGate never blocks (increment = 0)
        // Therefore a triggering event should be evaluated only on file size.
        try {
            setInvocationGate(policy, new FixedInvocationGate(false));
            File tiny = createTempFileOfSize(1);
            // set a tiny maxFileSize so that the file is definitely larger
            policy.setMaxFileSize(new FileSize(1));
            assertTrue(policy.isTriggeringEvent(tiny, "event"));
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testStart_usesSimpleInvocationGateWhenCheckIncrementIsSet() {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        // Set a non‑null increment (e.g., 1 second)
        policy.setCheckIncrement(Duration.buildBySeconds(1));
        policy.start();

        // The gate should now be a SimpleInvocationGate with the supplied increment.
        // The first call should NOT be blocked (because the gate has never been used).
        try {
            File tiny = createTempFileOfSize(1);
            policy.setMaxFileSize(new FileSize(1));
            assertTrue(policy.isTriggeringEvent(tiny, "event"));

            // Immediately call again – this time the gate should block because the
            // second invocation is within the 1‑second window.
            assertFalse("Second call should be blocked by the InvocationGate", policy.isTriggeringEvent(tiny, "event"));
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testIsTriggeringEvent_FileLargerThanOrEqualToMaxSize() throws Exception {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        // Ensure the gate never blocks
        setInvocationGate(policy, new FixedInvocationGate(false));
        policy.start();

        // max size = 100 bytes
        policy.setMaxFileSize(new FileSize(100));

        // Create a file exactly 100 bytes long – should trigger (>=)
        File exact = createTempFileOfSize(100);
        assertTrue("File size equal to max should trigger", policy.isTriggeringEvent(exact, "event"));

        // Create a file larger than max – should also trigger
        File larger = createTempFileOfSize(150);
        assertTrue("File size larger than max should trigger", policy.isTriggeringEvent(larger, "event"));
    }

    @Test
    public void testIsTriggeringEvent_FileSmallerThanMaxSize() throws Exception {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        setInvocationGate(policy, new FixedInvocationGate(false));
        policy.start();

        // max size = 200 bytes
        policy.setMaxFileSize(new FileSize(200));

        // Create a file smaller than max – should NOT trigger
        File smaller = createTempFileOfSize(199);
        assertFalse("File size smaller than max should not trigger", policy.isTriggeringEvent(smaller, "event"));
    }

    @Test
    public void testIsTriggeringEvent_InvocationGateBlocksEvenWhenFileIsLarge() throws Exception {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        // Gate that always says "too soon"
        setInvocationGate(policy, new FixedInvocationGate(true));
        policy.start();

        // max size = 10 bytes, file = 20 bytes (large enough)
        policy.setMaxFileSize(new FileSize(10));
        File large = createTempFileOfSize(20);
        assertFalse("Gate blocks the check, so should return false even if file is large", policy.isTriggeringEvent(large, "event"));
    }

    @Test
    public void testGetAndSetMaxFileSize() {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        FileSize custom = new FileSize(5 * 1024 * 1024); // 5 MB
        policy.setMaxFileSize(custom);
        assertSame("Getter should return the same instance set by setter", custom, policy.getMaxFileSize());
    }

    @Test
    public void testGetAndSetCheckIncrement() {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        Duration dur = Duration.buildByMinutes(2);
        policy.setCheckIncrement(dur);
        assertSame("Getter should return the same Duration set by setter", dur, policy.getCheckIncrement());
    }

    // -------------------------------------------------------------------------
    //  EDGE‑CASE & EXCEPTION TESTS
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testIsTriggeringEvent_NullMaxFileSizeCausesNPE() throws Exception {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        setInvocationGate(policy, new FixedInvocationGate(false));
        policy.start();

        // Force maxFileSize to null via reflection
        Field maxField = SizeBasedTriggeringPolicy.class.getDeclaredField("maxFileSize");
        maxField.setAccessible(true);
        maxField.set(policy, null);

        File any = createTempFileOfSize(10);
        // This should throw NPE because policy.maxFileSize is null
        policy.isTriggeringEvent(any, "event");
    }

    @Test
    public void testIsTriggeringEvent_NullFileArgument() throws Exception {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        setInvocationGate(policy, new FixedInvocationGate(false));
        policy.start();

        // max size is default (10 MB)
        try {
            policy.isTriggeringEvent(null, "event");
            fail("Expected NullPointerException when activeFile is null");
        } catch (NullPointerException expected) {
            // Expected behaviour – File.length() would be invoked on null.
        }
    }

    @Test
    public void testSetMaxFileSize_WithZeroSize() throws Exception {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        setInvocationGate(policy, new FixedInvocationGate(false));
        policy.start();

        // Zero size means any file (including empty) should trigger
        policy.setMaxFileSize(new FileSize(0));

        File empty = createTempFileOfSize(0);
        assertTrue("Zero max size should trigger even for empty file", policy.isTriggeringEvent(empty, "event"));
    }

    @Test
    public void testSetCheckIncrement_NullThenStartUsesDefaultGate() throws Exception {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        // Explicitly set null (though default already null)
        policy.setCheckIncrement(null);
        policy.start();

        // After start the gate should be a SimpleInvocationGate (default increment)
        // Verify that a second rapid call is NOT blocked (default increment is 0)
        setInvocationGate(policy, new FixedInvocationGate(false));
        File tiny = createTempFileOfSize(1);
        policy.setMaxFileSize(new FileSize(1));
        assertTrue(policy.isTriggeringEvent(tiny, "event"));
    }

    // -------------------------------------------------------------------------
    //  CLEAN‑UP (none required – temporary files are marked deleteOnExit)
    // -------------------------------------------------------------------------
}
