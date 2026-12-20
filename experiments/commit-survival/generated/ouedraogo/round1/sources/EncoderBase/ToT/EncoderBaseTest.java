package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link EncoderBase}.
 *
 * <p>
 * The class under test is abstract, therefore a minimal concrete implementation
 * {@code DummyEncoder} is provided inside the test suite.  The implementation
 * simply returns fixed byte arrays for {@code headerBytes()}, {@code encode()}
 * and {@code footerBytes()}.  The tests focus on the life‑cycle behaviour
 * defined in {@link EncoderBase}: {@code start()}, {@code stop()} and
 * {@code isStarted()}.
 * </p>
 *
 * <p>
 * The test cases cover:
 * <ul>
 *   <li>Normal start/stop transitions.</li>
 *   <li>Idempotent calls (starting an already‑started encoder, stopping an
 *       already‑stopped encoder).</li>
 *   <li>State visibility after a sequence of start/stop invocations.</li>
 *   <li>That the concrete subclass correctly inherits the life‑cycle methods
 *       while providing its own Encoder contract implementation.</li>
 * </ul>
 * </p>
 */
public class EncoderBaseTest {

    /**
     * Minimal concrete Encoder used only for exercising the inherited methods.
     */
    private static class DummyEncoder extends EncoderBase<String> implements Encoder<String> {

        @Override
        public byte[] headerBytes() {
            return "HEADER".getBytes();
        }

        @Override
        public byte[] encode(String event) {
            return event == null ? new byte[0] : event.getBytes();
        }

        @Override
        public byte[] footerBytes() {
            return "FOOTER".getBytes();
        }
    }

    private DummyEncoder encoder;

    @Before
    public void setUp() {
        encoder = new DummyEncoder();
    }

    /** 
     * Verify that a newly created encoder is not started. 
     */
    @Test
    public void testInitiallyNotStarted() {
        assertFalse("Encoder should be stopped after construction", encoder.isStarted());
    }

    /**
     * After calling {@code start()}, {@code isStarted()} must return {@code true}.
     */
    @Test
    public void testStartSetsStartedTrue() {
        encoder.start();
        assertTrue("Encoder should be started after calling start()", encoder.isStarted());
    }

    /**
     * After calling {@code stop()}, {@code isStarted()} must return {@code false}.
     */
    @Test
    public void testStopSetsStartedFalse() {
        // start first to ensure we are moving from true -> false
        encoder.start();
        assertTrue(encoder.isStarted());

        encoder.stop();
        assertFalse("Encoder should be stopped after calling stop()", encoder.isStarted());
    }

    /**
     * Starting an already started encoder must keep the state {@code true}
     * (idempotent behaviour).
     */
    @Test
    public void testStartIdempotent() {
        encoder.start();
        assertTrue(encoder.isStarted());

        // second start should not change the state
        encoder.start();
        assertTrue("Encoder should remain started after a second start()", encoder.isStarted());
    }

    /**
     * Stopping an already stopped encoder must keep the state {@code false}
     * (idempotent behaviour).
     */
    @Test
    public void testStopIdempotent() {
        // ensure encoder is stopped
        assertFalse(encoder.isStarted());

        encoder.stop();
        assertFalse("Encoder should stay stopped after a second stop()", encoder.isStarted());
    }

    /**
     * A sequence of start/stop/start should leave the encoder started.
     */
    @Test
    public void testStartStopStartSequence() {
        encoder.start();
        assertTrue(encoder.isStarted());

        encoder.stop();
        assertFalse(encoder.isStarted());

        encoder.start();
        assertTrue("Encoder should be started after start‑stop‑start sequence", encoder.isStarted());
    }

    /**
     * Verify that the concrete Encoder methods are callable and return the
     * expected byte arrays.  This also demonstrates that the abstract class does
     * not interfere with the subclass contract.
     */
    @Test
    public void testConcreteEncoderMethods() {
        // header
        byte[] header = encoder.headerBytes();
        assertArrayEquals("HEADER".getBytes(), header);

        // encode
        String payload = "test-event";
        byte[] encoded = encoder.encode(payload);
        assertArrayEquals(payload.getBytes(), encoded);

        // encode with null (edge case)
        byte[] encodedNull = encoder.encode(null);
        assertArrayEquals(new byte[0], encodedNull);

        // footer
        byte[] footer = encoder.footerBytes();
        assertArrayEquals("FOOTER".getBytes(), footer);
    }
}
