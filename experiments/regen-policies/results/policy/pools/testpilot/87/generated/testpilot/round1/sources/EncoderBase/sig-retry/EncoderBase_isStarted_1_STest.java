package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;

public class EncoderBase_isStarted_1_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete EncoderBase instance
        EncoderBase<String> encoder = new EncoderBase<String>() {
            @Override
            public byte[] encode(String event) {
                return new byte[0];
            }

            @Override
            public byte[] headerBytes() {
                // No header needed for this test
                return null;
            }

            @Override
            public byte[] footerBytes() {
                // No footer needed for this test
                return null;
            }

            // close() is not part of EncoderBase's contract, but we keep it as a no‑op helper
            public void close() {
                // no‑op
            }
        };

        // Before start() the encoder must report not started
        assertFalse("Encoder should not be started initially", encoder.isStarted());

        // After start() it must report started
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // After stop() it must report not started again
        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }
}
