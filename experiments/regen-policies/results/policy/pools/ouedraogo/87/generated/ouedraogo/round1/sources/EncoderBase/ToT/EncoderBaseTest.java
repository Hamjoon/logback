package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EncoderBase}.
 *
 * <p>The {@code EncoderBase} class is abstract and only supplies the
 * {@link LifeCycle} handling (started flag) together with the
 * {@link ContextAwareBase} implementation.  To test the concrete behaviour
 * we provide a minimal concrete subclass {@code DummyEncoder} that implements
 * the {@link Encoder} contract with trivial logic.</p>
 *
 * <p>The test cases cover:</p>
 * <ul>
 *   <li>Initial state of the {@code started} flag.</li>
 *   <li>Correct transition on {@code start()} and {@code stop()}.</li>
 *   <li>Idempotency of repeated {@code start()} / {@code stop()} calls.</li>
 *   <li>Sequence of start‑stop‑start and its effect on {@code isStarted()}.</li>
 *   <li>That the subclass can be instantiated without requiring any external
 *       dependencies (no mocking, no subclassing of library interfaces).</li>
 * </ul>
 */
public class EncoderBaseTest {

    /**
     * Minimal concrete implementation of {@link EncoderBase}.
     * <p>
     * The generic type is {@code String} and the three byte‑array methods
     * simply return constant byte arrays derived from the supplied strings.
     * This class is deliberately simple – its purpose is only to make
     * {@code EncoderBase} instantiable so that we can exercise the lifecycle
     * methods defined in the abstract base class.
     * </p>
     */
    private static class DummyEncoder extends EncoderBase<String> {

        @Override
        public byte[] headerBytes() {
            return "HEADER".getBytes();
        }

        @Override
        public byte[] encode(String event) {
            if (event == null) {
                return new byte[0];
            }
            return event.getBytes();
        }

        @Override
        public byte[] footerBytes() {
            return "FOOTER".getBytes();
        }
    }

    /** Helper to create a fresh encoder for each test. */
    private DummyEncoder newEncoder() {
        return new DummyEncoder();
    }

    @Test
    public void initialState_isStartedShouldBeFalse() {
        DummyEncoder encoder = newEncoder();
        assertFalse("Encoder should not be started immediately after construction", encoder.isStarted());
    }

    @Test
    public void start_shouldSetStartedTrue() {
        DummyEncoder encoder = newEncoder();
        encoder.start();
        assertTrue("Encoder.start() must set started flag to true", encoder.isStarted());
    }

    @Test
    public void stop_shouldSetStartedFalse() {
        DummyEncoder encoder = newEncoder();
        encoder.start();               // first put it into a started state
        encoder.stop();
        assertFalse("Encoder.stop() must reset started flag to false", encoder.isStarted());
    }

    @Test
    public void startIdempotent_multipleCallsLeaveStartedTrue() {
        DummyEncoder encoder = newEncoder();
        encoder.start();
        encoder.start();               // second call should have no adverse effect
        assertTrue("Repeated start() calls must keep started flag true", encoder.isStarted());
    }

    @Test
    public void stopIdempotent_multipleCallsLeaveStartedFalse() {
        DummyEncoder encoder = newEncoder();
        encoder.stop();                // stop without a prior start
        assertFalse("Calling stop() when not started must keep started flag false", encoder.isStarted());
        encoder.stop();                // second call – still false
        assertFalse("Repeated stop() calls must keep started flag false", encoder.isStarted());
    }

    @Test
    public void startStopStart_sequenceProducesCorrectTransitions() {
        DummyEncoder encoder = newEncoder();

        // 1st start
        encoder.start();
        assertTrue("After first start() encoder must be started", encoder.isStarted());

        // stop
        encoder.stop();
        assertFalse("After stop() encoder must not be started", encoder.isStarted());

        // 2nd start
        encoder.start();
        assertTrue("After second start() encoder must be started again", encoder.isStarted());
    }

    @Test
    public void encode_nullEventReturnsEmptyArray() {
        DummyEncoder encoder = newEncoder();
        byte[] result = encoder.encode(null);
        assertNotNull("encode(null) should never return null", result);
        assertEquals("encode(null) should return an empty byte array", 0, result.length);
    }

    @Test
    public void encode_nonNullEventReturnsCorrectBytes() {
        DummyEncoder encoder = newEncoder();
        String payload = "TestMessage";
        byte[] result = encoder.encode(payload);
        assertArrayEquals("Encoded bytes must match the UTF‑8 representation of the input string",
                payload.getBytes(), result);
    }

    @Test
    public void headerAndFooterBytes_areConstantAndNonNull() {
        DummyEncoder encoder = newEncoder();
        assertArrayEquals("Header bytes must be the constant string \"HEADER\"",
                "HEADER".getBytes(), encoder.headerBytes());
        assertArrayEquals("Footer bytes must be the constant string \"FOOTER\"",
                "FOOTER".getBytes(), encoder.footerBytes());
    }
}
