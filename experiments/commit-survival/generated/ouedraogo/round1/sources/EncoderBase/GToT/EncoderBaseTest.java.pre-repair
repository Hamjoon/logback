package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link EncoderBase}.
 *
 * <p>This test class creates a minimal concrete implementation of the abstract
 * {@code EncoderBase} so that the life‑cycle methods {@code start()}, {@code stop()}
 * and {@code isStarted()} can be exercised.  The concrete subclass also provides
 * trivial implementations of the {@link Encoder} methods so that the class can be
 * instantiated without using any external library code.</p>
 *
 * <p>The test suite covers:</p>
 * <ul>
 *   <li>Default state before any life‑cycle calls.</li>
 *   <li>Typical start/stop sequences.</li>
 *   <li>Idempotent calls (calling {@code start()} or {@code stop()} multiple times).</li>
 *   <li>Toggle behaviour (start → stop → start).</li>
 *   <li>Basic sanity of the {@code Encoder} contract (header, encode, footer).</li>
 * </ul>
 */
public class EncoderBaseTest {

    /**
     * A very small concrete implementation of {@link EncoderBase}.  It simply
     * returns constant byte arrays for the header/footer and returns the UTF‑8
     * bytes of a {@link String} for {@code encode}.  This is sufficient to
     * instantiate the abstract class without pulling in any other Logback
     * components.
     */
    private static class SimpleStringEncoder extends EncoderBase<String> {

        @Override
        public byte[] headerBytes() {
            return "HEADER".getBytes();
        }

        @Override
        public byte[] encode(String event) {
            // Accept a null event – return an empty array to keep the method
            // well‑behaved for edge‑case testing.
            return event == null ? new byte[0] : event.getBytes();
        }

        @Override
        public byte[] footerBytes() {
            return "FOOTER".getBytes();
        }
    }

    /** Helper to create a fresh encoder for each test. */
    private SimpleStringEncoder newEncoder() {
        return new SimpleStringEncoder();
    }

    /* --------------------------------------------------------------------- */
    /*                     Life‑cycle method basic tests                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testInitialState_isNotStarted() {
        SimpleStringEncoder encoder = newEncoder();
        assertFalse("Encoder should not be started before start() is called",
                encoder.isStarted());
    }

    @Test
    public void testStart_setsStartedTrue() {
        SimpleStringEncoder encoder = newEncoder();
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());
    }

    @Test
    public void testStop_resetsStartedFalse() {
        SimpleStringEncoder encoder = newEncoder();
        encoder.start();
        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }

    @Test
    public void testMultipleStart_isIdempotent() {
        SimpleStringEncoder encoder = newEncoder();
        encoder.start();
        encoder.start(); // second call should have no adverse effect
        assertTrue("Encoder should remain started after multiple start() calls",
                encoder.isStarted());
    }

    @Test
    public void testMultipleStop_isIdempotent() {
        SimpleStringEncoder encoder = newEncoder();
        encoder.start();
        encoder.stop();
        encoder.stop(); // second call should keep it stopped
        assertFalse("Encoder should remain stopped after multiple stop() calls",
                encoder.isStarted());
    }

    @Test
    public void testStartStopStart_sequence() {
        SimpleStringEncoder encoder = newEncoder();
        encoder.start();
        assertTrue(encoder.isStarted());

        encoder.stop();
        assertFalse(encoder.isStarted());

        encoder.start();
        assertTrue(encoder.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*                     Encoder contract sanity checks                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHeaderBytes_nonNull() {
        SimpleStringEncoder encoder = newEncoder();
        byte[] header = encoder.headerBytes();
        assertNotNull("headerBytes() must not return null", header);
        assertEquals("HEADER", new String(header));
    }

    @Test
    public void testFooterBytes_nonNull() {
        SimpleStringEncoder encoder = newEncoder();
        byte[] footer = encoder.footerBytes();
        assertNotNull("footerBytes() must not return null", footer);
        assertEquals("FOOTER", new String(footer));
    }

    @Test
    public void testEncode_normalString() {
        SimpleStringEncoder encoder = newEncoder();
        String msg = "test message";
        byte[] encoded = encoder.encode(msg);
        assertNotNull("encode() must not return null for non‑null input", encoded);
        assertEquals(msg, new String(encoded));
    }

    @Test
    public void testEncode_nullInput_returnsEmptyArray() {
        SimpleStringEncoder encoder = newEncoder();
        byte[] encoded = encoder.encode(null);
        assertNotNull("encode(null) should return a non‑null empty array", encoded);
        assertEquals("Empty array expected for null input", 0, encoded.length);
    }

    /* --------------------------------------------------------------------- */
    /*                     Edge‑case / exception considerations            */
    /* --------------------------------------------------------------------- */

    // The EncoderBase methods do not declare checked exceptions and have no
    // validation logic that throws RuntimeException.  Nevertheless we verify
    // that invoking them with atypical usage patterns does not cause
    // unexpected failures.

    @Test
    public void testStartAfterStop_withoutPriorStart() {
        SimpleStringEncoder encoder = newEncoder();
        // Directly stop before any start – should simply set started to false.
        encoder.stop();
        assertFalse("Encoder should remain not started after stop() without prior start()", encoder.isStarted());

        // Now start – should transition to started.
        encoder.start();
        assertTrue("Encoder should be started after start() following a stop()", encoder.isStarted());
    }

    @Test
    public void testStopWithoutStart_isGraceful() {
        SimpleStringEncoder encoder = newEncoder();
        // Stop without ever having started – should not throw.
        encoder.stop();
        assertFalse("Encoder should still be not started after stop() without prior start()", encoder.isStarted());
    }
}
