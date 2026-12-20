package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class EncoderBaseTest {

    /**
     * A minimal concrete implementation of {@link EncoderBase} so that we can
     * instantiate the abstract class and test its lifecycle methods.
     */
    private static class StringEncoder extends EncoderBase<String> {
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
     * Verify that a newly created EncoderBase instance is not started.
     */
    @Test
    public void testInitialState_notStarted() {
        EncoderBase<String> encoder = new StringEncoder();
        assertFalse("Encoder should not be started after construction", encoder.isStarted());
    }

    /**
     * Verify that calling {@code start()} sets the started flag to {@code true}.
     */
    @Test
    public void testStart_setsStartedTrue() {
        EncoderBase<String> encoder = new StringEncoder();
        encoder.start();
        assertTrue("Encoder should be started after calling start()", encoder.isStarted());
    }

    /**
     * Verify that calling {@code stop()} sets the started flag to {@code false}.
     */
    @Test
    public void testStop_setsStartedFalse() {
        EncoderBase<String> encoder = new StringEncoder();
        encoder.start(); // first start it
        encoder.stop();
        assertFalse("Encoder should not be started after calling stop()", encoder.isStarted());
    }

    /**
     * Verify a normal start‑stop sequence.
     */
    @Test
    public void testStartStopSequence() {
        EncoderBase<String> encoder = new StringEncoder();

        // start
        encoder.start();
        assertTrue(encoder.isStarted());

        // stop
        encoder.stop();
        assertFalse(encoder.isStarted());

        // start again
        encoder.start();
        assertTrue(encoder.isStarted());
    }

    /**
     * Edge case: calling {@code start()} multiple times should keep the encoder
     * in the started state without throwing an exception.
     */
    @Test
    public void testMultipleStarts() {
        EncoderBase<String> encoder = new StringEncoder();

        encoder.start();
        assertTrue(encoder.isStarted());

        // second start – should be idempotent
        encoder.start();
        assertTrue("Encoder should remain started after multiple start() calls", encoder.isStarted());
    }

    /**
     * Edge case: calling {@code stop()} multiple times should keep the encoder
     * in the stopped state without throwing an exception.
     */
    @Test
    public void testMultipleStops() {
        EncoderBase<String> encoder = new StringEncoder();

        // ensure we are in stopped state initially
        assertFalse(encoder.isStarted());

        // first stop – no effect but should not fail
        encoder.stop();
        assertFalse(encoder.isStarted());

        // second stop – still no effect
        encoder.stop();
        assertFalse("Encoder should remain stopped after multiple stop() calls", encoder.isStarted());
    }

    /**
     * Verify that the concrete implementation of {@code encode} works as expected,
     * ensuring that the abstract class does not interfere with subclass behaviour.
     */
    @Test
    public void testEncodeBehaviour() {
        StringEncoder encoder = new StringEncoder();
        String message = "test";

        byte[] encoded = encoder.encode(message);
        assertNotNull(encoded);
        assertArrayEquals(message.getBytes(), encoded);
    }

    /**
     * Edge case for {@code encode}: passing {@code null} should not throw an exception
     * and should return an empty byte array as defined by the concrete implementation.
     */
    @Test
    public void testEncodeNullEvent() {
        StringEncoder encoder = new StringEncoder();

        byte[] encoded = encoder.encode(null);
        assertNotNull("Encoding null should return a non‑null byte array", encoded);
        assertEquals("Encoding null should return an empty byte array", 0, encoded.length);
    }
}
