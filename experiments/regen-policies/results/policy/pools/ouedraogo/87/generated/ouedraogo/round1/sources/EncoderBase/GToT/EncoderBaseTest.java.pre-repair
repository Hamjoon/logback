package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link EncoderBase}.
 *
 * The class under test is abstract, therefore a minimal concrete subclass
 * {@code SimpleEncoder} is defined inside the test file solely to be able
 * to instantiate the object and exercise the concrete methods defined in
 * {@link EncoderBase} (i.e. {@code start()}, {@code stop()}, and
 * {@code isStarted()}).
 *
 * The tests cover:
 * <ul>
 *   <li>Default state before any lifecycle method is invoked.</li>
 *   <li>State after a single {@code start()} call.</li>
 *   <li>State after a {@code stop()} call (both after a start and without a prior start).</li>
 *   <li>Idempotency of repeated {@code start()} or {@code stop()} calls.</li>
 *   <li>Edge‑case sequences such as start‑stop‑start.</li>
 * </ul>
 *
 * No exception handling is required because the concrete methods do not
 * throw checked exceptions; nevertheless the tests verify that no
 * unexpected RuntimeException is produced.
 */
public class EncoderBaseTest {

    /**
     * Minimal concrete implementation of {@link EncoderBase}.
     * The generic type parameter is {@code String} but the concrete
     * implementation of {@code encode}, {@code headerBytes} and
     * {@code footerBytes} is irrelevant for the lifecycle tests.
     */
    private static class SimpleEncoder extends EncoderBase<String> {

        @Override
        public byte[] headerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] encode(String event) {
            return event == null ? new byte[0] : event.getBytes();
        }

        @Override
        public byte[] footerBytes() {
            return new byte[0];
        }
    }

    /**
     * Helper method to create a fresh encoder instance for each test.
     */
    private EncoderBase<String> newEncoder() {
        return new SimpleEncoder();
    }

    /*** 1. Verify the default state (not started) ***/
    @Test
    public void testDefaultNotStarted() {
        EncoderBase<String> encoder = newEncoder();
        assertFalse("Encoder should not be started after construction", encoder.isStarted());
    }

    /*** 2. Single start call sets started to true ***/
    @Test
    public void testStartSetsStartedTrue() {
        EncoderBase<String> encoder = newEncoder();
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());
    }

    /*** 3. Stop without prior start leaves started as false ***/
    @Test
    public void testStopWithoutStartLeavesNotStarted() {
        EncoderBase<String> encoder = newEncoder();
        encoder.stop();
        assertFalse("Encoder should remain not started after stop() without prior start()", encoder.isStarted());
    }

    /*** 4. Start then stop results in not started ***/
    @Test
    public void testStartThenStopResetsStarted() {
        EncoderBase<String> encoder = newEncoder();
        encoder.start();
        assertTrue("Pre‑condition failed: encoder should be started", encoder.isStarted());

        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }

    /*** 5. Repeated start calls are idempotent – still started ***/
    @Test
    public void testRepeatedStartIdempotent() {
        EncoderBase<String> encoder = newEncoder();
        encoder.start();
        encoder.start(); // second call should have no adverse effect
        assertTrue("Encoder should stay started after repeated start()", encoder.isStarted());
    }

    /*** 6. Repeated stop calls are idempotent – still not started ***/
    @Test
    public void testRepeatedStopIdempotent() {
        EncoderBase<String> encoder = newEncoder();
        encoder.start(); // bring to started state first
        encoder.stop();
        encoder.stop(); // second call should keep it not started
        assertFalse("Encoder should stay not started after repeated stop()", encoder.isStarted());
    }

    /*** 7. Sequence start‑stop‑start results in started ***/
    @Test
    public void testStartStopStartSequence() {
        EncoderBase<String> encoder = newEncoder();
        encoder.start();
        encoder.stop();
        encoder.start();
        assertTrue("Encoder should be started after start‑stop‑start sequence", encoder.isStarted());
    }

    /*** 8. Ensure no RuntimeException is thrown during normal lifecycle ***/
    @Test
    public void testLifecycleDoesNotThrow() {
        EncoderBase<String> encoder = newEncoder();
        try {
            encoder.start();
            encoder.stop();
            encoder.start();
        } catch (RuntimeException ex) {
            fail("Lifecycle methods should not throw RuntimeException, but got: " + ex);
        }
    }
}
