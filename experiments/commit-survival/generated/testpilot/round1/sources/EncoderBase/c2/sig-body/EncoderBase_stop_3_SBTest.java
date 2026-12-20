package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncoderBase_stop_3_SBTest {

    /**
     * Minimal concrete EncoderBase implementation needed for testing.
     */
    private static class TestEncoder extends EncoderBase<String> {
        @Override
        public byte[] encode(String event) {
            return new byte[0];
        }

        @Override
        public void close() {
            // no‑op
        }

        @Override
        public void init(java.io.OutputStream os) {
            // no‑op
        }
    }

    @Test
    public void testStop() {
        TestEncoder encoder = new TestEncoder();

        // start the encoder so that the internal 'started' flag becomes true
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // invoke the method under test
        encoder.stop();

        // verify that the 'started' flag has been cleared
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }
}
