package ch.qos.logback.core.encoder;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link EncoderBase}.
 * <p>
 * The tests verify the lifecycle handling (start/stop/isStarted) provided by the
 * {@link EncoderBase} class and also ensure that a concrete subclass can rely on
 * those implementations while providing its own {@code encode}, {@code headerBytes}
 * and {@code footerBytes} methods.
 * </p>
 */
public class EncoderBaseTest {

    /**
     * Minimal concrete implementation of {@link EncoderBase} used only for testing.
     * It works with {@link String} events and returns simple byte arrays.
     */
    private static class DummyStringEncoder extends EncoderBase<String> implements Encoder<String> {

        @Override
        public byte[] headerBytes() {
            return "HEADER".getBytes();
        }

        @Override
        public byte[] encode(String event) {
            // Return the UTF‑8 representation of the supplied string (null → empty array)
            return event == null ? new byte[0] : event.getBytes();
        }

        @Override
        public byte[] footerBytes() {
            return "FOOTER".getBytes();
        }
    }

    @Test
    public void testInitialState_isNotStarted() {
        DummyStringEncoder encoder = new DummyStringEncoder();
        assertFalse("Encoder should be not started initially", encoder.isStarted());
    }

    @Test
    public void testStart_setsStartedFlag() {
        DummyStringEncoder encoder = new DummyStringEncoder();
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());
    }

    @Test
    public void testStop_resetsStartedFlag() {
        DummyStringEncoder encoder = new DummyStringEncoder();
        encoder.start();
        assertTrue("Pre‑condition: encoder must be started", encoder.isStarted());

        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }

    @Test
    public void testStartStopIdempotence() {
        DummyStringEncoder encoder = new DummyStringEncoder();

        // multiple starts – flag must stay true
        encoder.start();
        encoder.start();
        assertTrue("Encoder should stay started after repeated start()", encoder.isStarted());

        // multiple stops – flag must stay false
        encoder.stop();
        encoder.stop();
        assertFalse("Encoder should stay stopped after repeated stop()", encoder.isStarted());
    }

    @Test
    public void testHeaderBytes_nonNullAndContent() {
        DummyStringEncoder encoder = new DummyStringEncoder();
        byte[] header = encoder.headerBytes();
        assertNotNull("headerBytes() must not return null", header);
        assertArrayEquals("HEADER".getBytes(), header);
    }

    @Test
    public void testFooterBytes_nonNullAndContent() {
        DummyStringEncoder encoder = new DummyStringEncoder();
        byte[] footer = encoder.footerBytes();
        assertNotNull("footerBytes() must not return null", footer);
        assertArrayEquals("FOOTER".getBytes(), footer);
    }

    @Test
    public void testEncode_regularString() {
        DummyStringEncoder encoder = new DummyStringEncoder();
        String payload = "test-message";
        byte[] encoded = encoder.encode(payload);
        assertNotNull("encode() must not return null for non‑null input", encoded);
        assertArrayEquals(payload.getBytes(), encoded);
    }

    @Test
    public void testEncode_nullInput_returnsEmptyArray() {
        DummyStringEncoder encoder = new DummyStringEncoder();
        byte[] encoded = encoder.encode(null);
        assertNotNull("encode(null) must not return null", encoded);
        assertEquals("encode(null) should return an empty array", 0, encoded.length);
    }

    @Test
    public void testLifecycleMethodsFromLifeCycleInterface() {
        // The EncoderBase implements LifeCycle, so the same methods must behave identically.
        DummyStringEncoder encoder = new DummyStringEncoder();

        // LifeCycle.start()
        ((LifeCycle) encoder).start();
        assertTrue("LifeCycle.start() must set started flag", encoder.isStarted());

        // LifeCycle.stop()
        ((LifeCycle) encoder).stop();
        assertFalse("LifeCycle.stop() must clear started flag", encoder.isStarted());

        // LifeCycle.isStarted()
        assertEquals("LifeCycle.isStarted() must reflect internal state",
                encoder.isStarted(),
                ((LifeCycle) encoder).isStarted());
    }
}
