package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import static org.junit.Assert.*;

public class EncoderBaseTest {

    /**
     * A minimal concrete implementation of {@link EncoderBase} required for testing.
     * It simply returns fixed byte arrays for the {@link Encoder} contract methods.
     */
    private static class TestEncoder extends EncoderBase<String> {
        @Override
        public byte[] headerBytes() {
            return "HEADER".getBytes();
        }

        @Override
        public byte[] encode(String event) {
            return (event == null ? "NULL" : event).getBytes();
        }

        @Override
        public byte[] footerBytes() {
            return "FOOTER".getBytes();
        }

        // The methods inherited from ContextAwareBase are not overridden;
        // default behaviour is sufficient for these tests.
    }

    /*** 1. List of public methods in EncoderBase ***/
    // public boolean isStarted()
    // public void start()
    // public void stop()

    /*** 2. Basic functionality tests ***/

    @Test
    public void testInitialState_isNotStarted() {
        EncoderBase<String> encoder = new TestEncoder();
        assertFalse("Encoder should not be started after construction", encoder.isStarted());
    }

    @Test
    public void testStart_setsStartedTrue() {
        EncoderBase<String> encoder = new TestEncoder();
        encoder.start();
        assertTrue("Encoder should be started after calling start()", encoder.isStarted());
    }

    @Test
    public void testStop_resetsStartedFalse() {
        EncoderBase<String> encoder = new TestEncoder();
        encoder.start(); // first put it into started state
        encoder.stop();
        assertFalse("Encoder should not be started after calling stop()", encoder.isStarted());
    }

    /*** 3. Edge‑case and idempotency tests ***/

    @Test
    public void testStart_idempotent() {
        EncoderBase<String> encoder = new TestEncoder();
        encoder.start();
        assertTrue(encoder.isStarted());
        // calling start again must leave the state unchanged (still true)
        encoder.start();
        assertTrue("Calling start() multiple times should keep the encoder started", encoder.isStarted());
    }

    @Test
    public void testStop_withoutStart_staysFalse() {
        EncoderBase<String> encoder = new TestEncoder();
        // encoder is not started yet
        encoder.stop();
        assertFalse("Calling stop() on a non‑started encoder should keep it not started", encoder.isStarted());
    }

    @Test
    public void testStop_idempotentAfterStart() {
        EncoderBase<String> encoder = new TestEncoder();
        encoder.start();
        encoder.stop();
        assertFalse(encoder.isStarted());
        // second stop should not change the state (still false)
        encoder.stop();
        assertFalse("Calling stop() multiple times should keep the encoder not started", encoder.isStarted());
    }

    @Test
    public void testStartThenStopThenStartAgain() {
        EncoderBase<String> encoder = new TestEncoder();
        encoder.start();
        assertTrue(encoder.isStarted());
        encoder.stop();
        assertFalse(encoder.isStarted());
        encoder.start();
        assertTrue("Encoder should be startable again after being stopped", encoder.isStarted());
    }

    /*** 4. Verify that the concrete subclass correctly fulfills Encoder contract ***/

    @Test
    public void testHeaderBytes_nonNull() {
        EncoderBase<String> encoder = new TestEncoder();
        assertNotNull("headerBytes() must not return null", encoder.headerBytes());
        assertArrayEquals("HEADER".getBytes(), encoder.headerBytes());
    }

    @Test
    public void testFooterBytes_nonNull() {
        EncoderBase<String> encoder = new TestEncoder();
        assertNotNull("footerBytes() must not return null", encoder.footerBytes());
        assertArrayEquals("FOOTER".getBytes(), encoder.footerBytes());
    }

    @Test
    public void testEncode_handlesNullEvent() {
        EncoderBase<String> encoder = new TestEncoder();
        byte[] result = encoder.encode(null);
        assertNotNull("encode(null) must not return null", result);
        assertArrayEquals("NULL".getBytes(), result);
    }

    @Test
    public void testEncode_transformsString() {
        EncoderBase<String> encoder = new TestEncoder();
        String message = "HelloWorld";
        assertArrayEquals(message.getBytes(), encoder.encode(message));
    }
}
