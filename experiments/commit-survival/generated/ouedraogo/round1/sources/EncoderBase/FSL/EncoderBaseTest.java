package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link EncoderBase}.
 *
 * The abstract class is exercised through a minimal concrete implementation
 * that supplies the three abstract {@link Encoder} methods.  The tests verify
 * the lifecycle contract provided by {@code EncoderBase} – namely that
 * {@link #start()}, {@link #stop()} and {@link #isStarted()} behave as
 * specified.
 */
public class EncoderBaseTest {

    /**
     * A tiny concrete encoder used only for exercising the {@code EncoderBase}
     * lifecycle methods.  It returns empty byte arrays for all encoding
     * operations because the content of those arrays is irrelevant for the
     * lifecycle tests.
     */
    private static class SimpleStringEncoder extends EncoderBase<String> {
        @Override
        public byte[] headerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] encode(String event) {
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            return new byte[0];
        }
    }

    /**
     * Verify that a freshly created encoder reports {@code false} for
     * {@link #isStarted()}.
     */
    @Test
    public void testInitialStateNotStarted() {
        SimpleStringEncoder encoder = new SimpleStringEncoder();
        assertFalse("Encoder should not be started immediately after construction", encoder.isStarted());
    }

    /**
     * Verify that {@link #start()} sets the internal {@code started} flag to
     * {@code true} and that {@link #isStarted()} reflects this change.
     */
    @Test
    public void testStartSetsStartedFlag() {
        SimpleStringEncoder encoder = new SimpleStringEncoder();
        encoder.start();
        assertTrue("Encoder should be started after calling start()", encoder.isStarted());
    }

    /**
     * Verify that {@link #stop()} resets the internal {@code started} flag to
     * {@code false} and that {@link #isStarted()} reflects this change.
     */
    @Test
    public void testStopResetsStartedFlag() {
        SimpleStringEncoder encoder = new SimpleStringEncoder();
        encoder.start();            // put it into started state first
        encoder.stop();
        assertFalse("Encoder should not be started after calling stop()", encoder.isStarted());
    }

    /**
     * Repeated calls to {@link #start()} must leave the encoder in the started
     * state without throwing exceptions.
     */
    @Test
    public void testMultipleStartsLeaveStarted() {
        SimpleStringEncoder encoder = new SimpleStringEncoder();
        encoder.start();
        encoder.start(); // second call – should be idempotent
        assertTrue("Encoder should remain started after multiple start() calls", encoder.isStarted());
    }

    /**
     * Repeated calls to {@link #stop()} must leave the encoder in the stopped
     * state without throwing exceptions.
     */
    @Test
    public void testMultipleStopsLeaveStopped() {
        SimpleStringEncoder encoder = new SimpleStringEncoder();
        encoder.start(); // ensure we are started first
        encoder.stop();
        encoder.stop(); // second call – should be idempotent
        assertFalse("Encoder should remain stopped after multiple stop() calls", encoder.isStarted());
    }

    /**
     * Transition sequence: start → stop → start should correctly toggle the
     * {@code started} flag each time.
     */
    @Test
    public void testStartStopStartSequence() {
        SimpleStringEncoder encoder = new SimpleStringEncoder();

        encoder.start();
        assertTrue("After first start, encoder must be started", encoder.isStarted());

        encoder.stop();
        assertFalse("After stop, encoder must be stopped", encoder.isStarted());

        encoder.start();
        assertTrue("After second start, encoder must be started again", encoder.isStarted());
    }
}
