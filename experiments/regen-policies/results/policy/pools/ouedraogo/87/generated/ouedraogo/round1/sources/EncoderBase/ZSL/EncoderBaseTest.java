package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Unit tests for {@link EncoderBase}.
 *
 * Since {@code EncoderBase} is abstract we provide a minimal concrete implementation
 * {@link SimpleEncoder} that supplies the required {@link Encoder} methods.
 *
 * The tests focus on the lifecycle handling provided by {@code EncoderBase}
 * (i.e. {@code start()}, {@code stop()}, {@code isStarted()}) and verify that
 * the concrete encoder methods behave as expected.
 */
public class EncoderBaseTest {

    /**
     * A tiny concrete encoder used only for testing the behaviour of
     * {@link EncoderBase}. It encodes a {@link String} into UTF‑8 bytes,
     * and returns constant header/footer byte arrays.
     */
    private static class SimpleEncoder extends EncoderBase<String> implements Encoder<String> {

        @Override
        public byte[] headerBytes() {
            return "HDR".getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public byte[] encode(String event) {
            if (event == null) {
                return new byte[0];
            }
            return event.getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public byte[] footerBytes() {
            return "FTR".getBytes(StandardCharsets.UTF_8);
        }
    }

    /** Verify that a freshly created encoder reports not started. */
    @Test
    public void testInitialStartedState() {
        SimpleEncoder encoder = new SimpleEncoder();
        assertFalse("Encoder should not be started after construction", encoder.isStarted());
    }

    /** Verify that {@code start()} sets the started flag to true. */
    @Test
    public void testStartSetsStartedTrue() {
        SimpleEncoder encoder = new SimpleEncoder();
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());
    }

    /** Verify that {@code stop()} resets the started flag to false. */
    @Test
    public void testStopSetsStartedFalse() {
        SimpleEncoder encoder = new SimpleEncoder();
        encoder.start();
        assertTrue("Pre‑condition failed: encoder must be started before stop()", encoder.isStarted());

        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }

    /** Verify that calling {@code start()} multiple times does not toggle the flag. */
    @Test
    public void testStartIdempotent() {
        SimpleEncoder encoder = new SimpleEncoder();
        encoder.start();
        boolean firstState = encoder.isStarted();

        encoder.start(); // second call
        assertEquals("Calling start() repeatedly should keep the same started state", firstState, encoder.isStarted());
    }

    /** Verify that {@code encode()} returns the UTF‑8 representation of the input string. */
    @Test
    public void testEncodeReturnsExpectedBytes() {
        SimpleEncoder encoder = new SimpleEncoder();
        String input = "Hello, World!";
        byte[] expected = input.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Encoded bytes should match UTF‑8 representation of the input", expected, encoder.encode(input));
    }

    /** Verify that {@code encode()} gracefully handles a null input. */
    @Test
    public void testEncodeNullInput() {
        SimpleEncoder encoder = new SimpleEncoder();
        assertArrayEquals("Encoding null should return an empty byte array", new byte[0], encoder.encode(null));
    }

    /** Verify that {@code headerBytes()} returns the constant header. */
    @Test
    public void testHeaderBytes() {
        SimpleEncoder encoder = new SimpleEncoder();
        byte[] expected = "HDR".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Header bytes should match the expected constant", expected, encoder.headerBytes());
    }

    /** Verify that {@code footerBytes()} returns the constant footer. */
    @Test
    public void testFooterBytes() {
        SimpleEncoder encoder = new SimpleEncoder();
        byte[] expected = "FTR".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Footer bytes should match the expected constant", expected, encoder.footerBytes());
    }

    /**
     * Ensure that lifecycle methods do not interfere with the functional
     * encoder methods (header, encode, footer).
     */
    @Test
    public void testLifecycleDoesNotAffectEncoding() {
        SimpleEncoder encoder = new SimpleEncoder();

        // Before start
        assertArrayEquals("Header before start", "HDR".getBytes(StandardCharsets.UTF_8), encoder.headerBytes());
        assertArrayEquals("Footer before start", "FTR".getBytes(StandardCharsets.UTF_8), encoder.footerBytes());

        // After start
        encoder.start();
        assertTrue(encoder.isStarted());
        assertArrayEquals("Header after start", "HDR".getBytes(StandardCharsets.UTF_8), encoder.headerBytes());
        assertArrayEquals("Footer after start", "FTR".getBytes(StandardCharsets.UTF_8), encoder.footerBytes());

        // After stop
        encoder.stop();
        assertFalse(encoder.isStarted());
        assertArrayEquals("Header after stop", "HDR".getBytes(StandardCharsets.UTF_8), encoder.headerBytes());
        assertArrayEquals("Footer after stop", "FTR".getBytes(StandardCharsets.UTF_8), encoder.footerBytes());
    }
}
