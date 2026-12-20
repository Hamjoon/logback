package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicyTest {

    /**
     * Helper that creates a temporary file with the exact size given.
     */
    private File createTempFileOfSize(long size) throws Exception {
        File tmp = File.createTempFile("sbtp-test", ".log");
        tmp.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            // write a single byte repeatedly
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

    @Test
    public void testDefaultMaxFileSize() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE,
                policy.getMaxFileSize().getSize());
    }

    @Test
    public void testSetAndGetMaxFileSize() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        FileSize custom = new FileSize(5L * 1024 * 1024); // 5 MB
        policy.setMaxFileSize(custom);
        assertSame(custom, policy.getMaxFileSize());
    }

    @Test
    public void testIsTriggeringEventWhenFileSizeExceeds() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // make file larger than default max (10 MB)
        File large = createTempFileOfSize(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE + 1);
        policy.start(); // ensure policy is started
        assertTrue(policy.isTriggeringEvent(large, new Object()));
    }

    @Test
    public void testIsTriggeringEventWhenFileSizeBelow() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // make file smaller than default max (10 MB)
        File small = createTempFileOfSize(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE - 1);
        policy.start();
        assertFalse(policy.isTriggeringEvent(small, new Object()));
    }

    @Test
    public void testIsTriggeringEventWhenFileSizeEquals() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // file exactly equal to max size
        File exact = createTempFileOfSize(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE);
        policy.start();
        assertTrue(policy.isTriggeringEvent(exact, new Object()));
    }

    @Test
    public void testIsTriggeringEventRespectsInvocationGate() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // set a 1‑second increment so that two back‑to‑back calls are throttled
        policy.setCheckIncrement(Duration.buildByMilliseconds(1000));
        policy.start();

        // file larger than max to guarantee the size condition would be true
        File large = createTempFileOfSize(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE + 1);

        // first call – gate is not “too soon”
        assertTrue(policy.isTriggeringEvent(large, new Object()));

        // second call immediately – should be blocked by the gate
        assertFalse(policy.isTriggeringEvent(large, new Object()));
    }

    @Test
    public void testStartInitialisesInvocationGateWhenCheckIncrementSet() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        Duration inc = Duration.buildByMilliseconds(500);
        policy.setCheckIncrement(inc);
        policy.start();

        // use reflection to obtain the private InvocationGate field
        Field gateField = SizeBasedTriggeringPolicy.class.getDeclaredField("invocationGate");
        gateField.setAccessible(true);
        Object gate = gateField.get(policy);

        assertNotNull(gate);
        assertTrue(gate instanceof SimpleInvocationGate);
    }

    @Test
    public void testSetMaxFileSizeNullLeadsToNPEOnTriggerCheck() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(null); // deliberately break the policy
        File any = createTempFileOfSize(1);
        policy.start();
        try {
            policy.isTriggeringEvent(any, new Object());
            fail("Expected NullPointerException because maxFileSize is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testSetCheckIncrementNullFallsBackToDefaultGate() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setCheckIncrement(null); // explicit null
        policy.start();

        // reflection to ensure the gate is a SimpleInvocationGate (default)
        Field gateField = SizeBasedTriggeringPolicy.class.getDeclaredField("invocationGate");
        gateField.setAccessible(true);
        Object gate = gateField.get(policy);
        assertTrue(gate instanceof SimpleInvocationGate);
    }

    @Test(expected = NullPointerException.class)
    public void testIsTriggeringEventWithNullFileThrowsNPE() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.start();
        policy.isTriggeringEvent(null, new Object());
    }

    @Test
    public void testIsTriggeringEventIgnoresNullEvent() throws Exception {
        // The implementation never touches the event, so a null event should be fine
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        File small = createTempFileOfSize(1);
        policy.start();
        assertFalse(policy.isTriggeringEvent(small, null));
    }
}
