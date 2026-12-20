package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;

public class EncoderBase_stop_3_STest {

    @Test
    public void testStop() {
        // Create a concrete EncoderBase instance (EncoderBase is abstract)
        EncoderBase<String> encoder = new EncoderBase<String>() {
            @Override
            public byte[] encode(String event) {
                // Simple stub implementation – not used in this test
                return event != null ? event.getBytes() : new byte[0];
            }

            @Override
            public byte[] headerBytes() {
                // Stub header – not relevant for this test
                return new byte[0];
            }

            @Override
            public byte[] footerBytes() {
                // Stub footer – not relevant for this test
                return new byte[0];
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

        // Calling stop() again must leave the encoder in the stopped state and not throw
        encoder.stop();
        assertFalse("Encoder should remain stopped after a second stop()", encoder.isStarted());
    }
}
