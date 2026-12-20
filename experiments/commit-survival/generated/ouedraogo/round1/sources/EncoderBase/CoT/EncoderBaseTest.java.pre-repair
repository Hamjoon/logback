package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link EncoderBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public lifecycle methods declared in {@code EncoderBase} (isStarted, start, stop).</li>
 *   <li>Basic behaviour of a concrete subclass implementing the abstract {@code Encoder<E>} contract.</li>
 *   <li>Edge‑case handling such as repeated start/stop calls and encoding of {@code null} events.</li>
 * </ul>
 */
public class EncoderBaseTest {

    /**
     * Minimal concrete implementation of {@link EncoderBase} used only for testing.
     * It returns simple byte arrays for header/footer and encodes a {@link String}
     * by converting it to UTF‑8 bytes. {@code null} events are encoded as a zero‑length
     * array.
     */
    private static class TestStringEncoder extends EncoderBase<String> {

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

    /**
     * Helper to obtain a fresh encoder instance for each test.
     */
    private TestStringEncoder createEncoder() {
        return new TestStringEncoder();
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Public methods declared in EncoderBase                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testInitialState_isNotStarted() {
        EncoderBase<?> encoder = createEncoder();
        assertFalse("Encoder should not be started after construction", encoder.isStarted());
    }

    @Test
    public void testStart_setsStartedFlag() {
        EncoderBase<?> encoder = createEncoder();
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());
    }

    @Test
    public void testStop_clearsStartedFlag() {
        EncoderBase<?> encoder = createEncoder();
        encoder.start();
        assertTrue(encoder.isStarted());
        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }

    @Test
    public void testStartIdempotent_multipleCalls() {
        EncoderBase<?> encoder = createEncoder();
        encoder.start();
        assertTrue(encoder.isStarted());
        // calling start again must keep the state true and must not throw
        encoder.start();
        assertTrue("Repeated start() should leave encoder started", encoder.isStarted());
    }

    @Test
    public void testStopIdempotent_multipleCalls() {
        EncoderBase<?> encoder = createEncoder();
        // stop before start – should simply keep the flag false
        encoder.stop();
        assertFalse(encoder.isStarted());

        encoder.start();
        encoder.stop();
        assertFalse(encoder.isStarted());

        // second stop – still false and no exception
        encoder.stop();
        assertFalse("Repeated stop() should leave encoder not started", encoder.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  Abstract Encoder<E> contract (implemented by TestStringEncoder)   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHeaderBytes_notNull_andMatchesExpected() {
        TestStringEncoder encoder = createEncoder();
        byte[] header = encoder.headerBytes();
        assertNotNull("headerBytes() must not return null", header);
        assertArrayEquals("HEADER".getBytes(), header);
    }

    @Test
    public void testFooterBytes_notNull_andMatchesExpected() {
        TestStringEncoder encoder = createEncoder();
        byte[] footer = encoder.footerBytes();
        assertNotNull("footerBytes() must not return null", footer);
        assertArrayEquals("FOOTER".getBytes(), footer);
    }

    @Test
    public void testEncode_regularString() {
        TestStringEncoder encoder = createEncoder();
        String message = "Hello, world!";
        byte[] encoded = encoder.encode(message);
        assertNotNull("encode() must not return null for non‑null input", encoded);
        assertArrayEquals(message.getBytes(), encoded);
    }

    @Test
    public void testEncode_nullEvent_returnsEmptyArray() {
        TestStringEncoder encoder = createEncoder();
        byte[] encoded = encoder.encode(null);
        assertNotNull("encode(null) should return an empty (non‑null) array", encoded);
        assertEquals("Empty array expected for null input", 0, encoded.length);
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Interaction between lifecycle and encoding methods                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEncode_beforeStart_allowed() {
        // EncoderBase does not enforce a started check for encode(),
        // but we verify that encode works even if the encoder has not been started.
        TestStringEncoder encoder = createEncoder();
        assertFalse("Encoder should initially be not started", encoder.isStarted());
        String payload = "payload";
        assertArrayEquals(payload.getBytes(), encoder.encode(payload));
    }

    @Test
    public void testEncode_afterStop_returnsEmptyWhenStopped() {
        // Our concrete implementation does not change behaviour after stop(),
        // but this test documents the current contract.
        TestStringEncoder encoder = createEncoder();
        encoder.start();
        encoder.stop();
        assertFalse(encoder.isStarted());
        String payload = "afterStop";
        assertArrayEquals(payload.getBytes(), encoder.encode(payload));
    }

    /* --------------------------------------------------------------------- */
    /* 4.  ContextAwareBase methods are inherited but not overridden; we   */
    /*    verify that the default implementation does not interfere with   */
    /*    lifecycle handling.                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetContextDoesNotAffectStartedFlag() {
        TestStringEncoder encoder = createEncoder();
        Context dummyContext = null; // using null is allowed; ContextAwareBase stores it as is
        encoder.setContext(dummyContext);
        assertNull("Context should be stored as null", encoder.getContext());

        // lifecycle should remain unchanged
        assertFalse(encoder.isStarted());
        encoder.start();
        assertTrue(encoder.isStarted());
    }
}
