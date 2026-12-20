package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncoderBase_stop_3_STest {

    @Test
    public void testStop() {
        // Create a minimal concrete EncoderBase instance
        EncoderBase<String> encoder = new EncoderBase<String>() {
            @Override
            public void doEncode(String event) {
                // no‑op
            }

            @Override
            public void close() {
                // no‑op
            }

            @Override
            public void init(java.io.OutputStream os) {
                // no‑op
            }
        };

        // Initially the encoder must not be started
        assertFalse("Encoder should be stopped initially", encoder.isStarted());

        // Start the encoder and verify the state
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // Stop the encoder and verify the state changes to stopped
        encoder.stop();
        assertFalse("Encoder should be stopped after stop()", encoder.isStarted());

        // Calling stop() again must leave the encoder in the stopped state without error
        encoder.stop();
        assertFalse("Encoder should remain stopped after a second stop()", encoder.isStarted());
    }
}
