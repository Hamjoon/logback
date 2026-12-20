package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncoderBase_isStarted_1_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete EncoderBase instance
        EncoderBase<String> encoder = new EncoderBase<String>() {
            @Override
            public byte[] encode(String event) {
                // Simple encoding – not relevant for the started flag test
                return event.getBytes();
            }

            @Override
            public byte[] headerBytes() {
                // No header needed for this test
                return new byte[0];
            }

            @Override
            public byte[] footerBytes() {
                // No footer needed for this test
                return new byte[0];
            }
        };

        // Initially the encoder should not be started
        assertFalse("Encoder should be not started before start()", encoder.isStarted());

        // Start the encoder and verify the flag becomes true
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // Stop the encoder and verify the flag returns to false
        encoder.stop();
        assertFalse("Encoder should be not started after stop()", encoder.isStarted());
    }
}
