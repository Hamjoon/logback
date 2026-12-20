package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link EncoderBase}.
 *
 * The abstract class is exercised through a minimal concrete implementation
 * defined inside the test class.  The implementation simply returns fixed
 * byte arrays for the abstract {@code Encoder} methods – the behaviour of
 * those methods is not the focus of these tests; we only need a concrete
 * instance to verify the lifecycle methods defined in {@code EncoderBase}.
 */
public class EncoderBaseTest {

    /**
     * Minimal concrete encoder used only to instantiate {@link EncoderBase}.
     */
    private static class SimpleStringEncoder extends EncoderBase<String> {

        @Override
        public byte[] headerBytes() {
            return new byte[]{'H'};
        }

        @Override
        public byte[] encode(String event) {
            return event == null ? new byte[0] : event.getBytes();
        }

        @Override
        public byte[] footerBytes() {
            return new byte[]{'F'};
        }
    }

    /**
     * Helper to create a fresh encoder instance for each test.
     */
    private EncoderBase<String> createEncoder() {
        return new SimpleStringEncoder();
    }

    // -----------------------------------------------------------------
    //  Public method signatures extracted from EncoderBase
    // -----------------------------------------------------------------
    // public boolean isStarted()
    // public void start()
    // public void stop()
    // -----------------------------------------------------------------

    /** Verify the initial state of a newly created encoder. */
    @Test
    public void testInitialState_NotStarted() {
        EncoderBase<String> encoder = createEncoder();
        assertFalse("Encoder should not be started immediately after construction", encoder.isStarted());
    }

    /** Basic start/stop lifecycle test. */
    @Test
    public void testStartAndStopLifecycle() {
        EncoderBase<String> encoder = createEncoder();

        // start
        encoder.start();
        assertTrue("Encoder should report started after start()", encoder.isStarted());

        // stop
        encoder.stop();
        assertFalse("Encoder should report not started after stop()", encoder.isStarted());
    }

    /** Starting an already started encoder should keep it in the started state. */
    @Test
    public void testStartWhenAlreadyStarted() {
        EncoderBase<String> encoder = createEncoder();

        encoder.start();
        assertTrue(encoder.isStarted());

        // second start – should remain started and not throw
        encoder.start();
        assertTrue("Encoder should remain started after a second start()", encoder.isStarted());
    }

    /** Stopping an encoder that has not been started should leave it not started. */
    @Test
    public void testStopWhenNeverStarted() {
        EncoderBase<String> encoder = createEncoder();

        // stop without prior start – should stay not started and not throw
        encoder.stop();
        assertFalse("Encoder should remain not started after stop() without prior start()", encoder.isStarted());
    }

    /** Repeated start/stop cycles should toggle the state correctly. */
    @Test
    public void testRepeatedStartStopCycles() {
        EncoderBase<String> encoder = createEncoder();

        for (int i = 0; i < 5; i++) {
            encoder.start();
            assertTrue("Cycle " + i + ": should be started after start()", encoder.isStarted());

            encoder.stop();
            assertFalse("Cycle " + i + ": should be not started after stop()", encoder.isStarted());
        }
    }

    /** Verify that the concrete implementation of Encoder methods works independently. */
    @Test
    public void testConcreteEncoderMethods() {
        SimpleStringEncoder encoder = new SimpleStringEncoder();

        // headerBytes and footerBytes are simple constants
        assertArrayEquals(new byte[]{'H'}, encoder.headerBytes());
        assertArrayEquals(new byte[]{'F'}, encoder.footerBytes());

        // encode with a regular string
        String msg = "test";
        assertArrayEquals(msg.getBytes(), encoder.encode(msg));

        // encode with null – should return empty array (our simple implementation)
        assertArrayEquals(new byte[0], encoder.encode(null));
    }

    // -----------------------------------------------------------------
    //  Edge‑case & exception handling considerations
    // -----------------------------------------------------------------
    // The lifecycle methods do not declare checked exceptions and have no
    // documented side effects beyond toggling the internal boolean flag.
    // Therefore the only meaningful edge cases are multiple invocations
    // and invoking stop() before start().
    // The tests above cover those scenarios.
    // -----------------------------------------------------------------
}
