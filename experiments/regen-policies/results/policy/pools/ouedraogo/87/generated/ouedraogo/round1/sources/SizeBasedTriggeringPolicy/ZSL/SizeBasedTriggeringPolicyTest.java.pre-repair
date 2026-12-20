package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SizeBasedTriggeringPolicyTest {

    /**
     * Helper {@link InvocationGate} that always reports that the invocation is
     * too soon. This allows us to test the short‑circuit logic inside
     * {@link SizeBasedTriggeringPolicy#isTriggeringEvent(File, Object)}.
     */
    private static class AlwaysTooSoonGate implements InvocationGate {
        @Override
        public boolean isTooSoon(long currentTime) {
            return true;
        }
    }

    /**
     * Helper {@link InvocationGate} that never blocks the call.
     */
    private static class AlwaysAllowGate implements InvocationGate {
        @Override
        public boolean isTooSoon(long currentTime) {
            return false;
        }
    }

    @Test
    public void defaultMaxFileSize_isTenMegabytes() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE,
                policy.getMaxFileSize().getSize());
    }

    @Test
    public void setAndGetMaxFileSize_works() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        FileSize newSize = new FileSize(12345L);
        policy.setMaxFileSize(newSize);
        assertSame(newSize, policy.getMaxFileSize());
        assertEquals(12345L, policy.getMaxFileSize().getSize());
    }

    @Test
    public void setAndGetCheckIncrement_works() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        Duration dur = Duration.buildBySeconds(5);
        policy.setCheckIncrement(dur);
        assertSame(dur, policy.getCheckIncrement());
    }

    @Test
    public void start_initialisesLifecycle_andInvocationGateWhenIncrementIsSet() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        Duration increment = Duration.buildByMilliseconds(200);
        policy.setCheckIncrement(increment);

        // before start the policy is not started
        assertFalse(policy.isStarted());

        policy.start();

        // after start the lifecycle flag must be true
        assertTrue(policy.isStarted());

        // the invocationGate field should now be an instance of SimpleInvocationGate
        assertThat(policy.invocationGate, instanceOf(SimpleInvocationGate.class));
    }

    @Test
    public void start_keepsDefaultInvocationGateWhenNoIncrement() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // ensure checkIncrement is null (the default)
        assertNull(policy.getCheckIncrement());

        policy.start();

        // still started
        assertTrue(policy.isStarted());

        // default gate is a SimpleInvocationGate (no increment)
        assertThat(policy.invocationGate, instanceOf(SimpleInvocationGate.class));
    }

    @Test
    public void isTriggeringEvent_returnsFalseWhenGateBlocksEvenIfSizeExceeded() throws IOException {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // make the gate always block
        policy.invocationGate = new AlwaysTooSoonGate();

        // set a tiny max size so the temporary file will exceed it
        policy.setMaxFileSize(new FileSize(10L));

        File temp = File.createTempFile("sbtp-test-", ".log");
        try (FileOutputStream fos = new FileOutputStream(temp)) {
            // write 20 bytes (>10)
            fos.write(new byte[20]);
        }

        boolean result = policy.isTriggeringEvent(temp, new Object());
        assertFalse("Gate blocks, should not trigger", result);
    }

    @Test
    public void isTriggeringEvent_returnsTrueWhenSizeExceededAndGateAllows() throws IOException {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // make sure the gate never blocks
        policy.invocationGate = new AlwaysAllowGate();

        // set max size to 10 bytes
        policy.setMaxFileSize(new FileSize(10L));

        File temp = File.createTempFile("sbtp-test-", ".log");
        try (FileOutputStream fos = new FileOutputStream(temp)) {
            // write 15 bytes (>10)
            fos.write(new byte[15]);
        }

        boolean result = policy.isTriggeringEvent(temp, new Object());
        assertTrue("Size exceeded and gate allows, should trigger", result);
    }

    @Test
    public void isTriggeringEvent_returnsFalseWhenSizeNotExceeded() throws IOException {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // gate that never blocks
        policy.invocationGate = new AlwaysAllowGate();

        // set max size to 100 bytes
        policy.setMaxFileSize(new FileSize(100L));

        File temp = File.createTempFile("sbtp-test-", ".log");
        try (FileOutputStream fos = new FileOutputStream(temp)) {
            // write 50 bytes (<100)
            fos.write(new byte[50]);
        }

        boolean result = policy.isTriggeringEvent(temp, new Object());
        assertFalse("Size not exceeded, should not trigger", result);
    }
}
