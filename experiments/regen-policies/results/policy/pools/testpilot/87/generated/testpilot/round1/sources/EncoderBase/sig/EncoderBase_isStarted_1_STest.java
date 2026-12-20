package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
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
