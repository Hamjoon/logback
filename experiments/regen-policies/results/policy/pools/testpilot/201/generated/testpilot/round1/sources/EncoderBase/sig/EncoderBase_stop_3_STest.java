package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncoderBase_stop_3_STest {

    // Minimal concrete implementation of the abstract EncoderBase
    static class TestEncoder extends EncoderBase<Object> {
        @Override
        public byte[] encode(Object event) {
            return new byte[0];
        }

        @Override
        public byte[] headerBytes() {
            return null;
        }

        @Override
        public byte[] footerBytes() {
            return null;
        }
    }

    @Test
    public void testStop() {
        TestEncoder encoder = new TestEncoder();

        // Encoder should not be started initially
        assertFalse("Encoder should be initially stopped", encoder.isStarted());

        // Start the encoder and verify the state
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // Stop the encoder and verify the state changes to stopped
        encoder.stop();
        assertFalse("Encoder should be stopped after stop()", encoder.isStarted());

        // Re‑invoking stop() must not change the state or throw an exception
        encoder.stop();
        assertFalse("Encoder should remain stopped after a second stop()", encoder.isStarted());
    }
}
