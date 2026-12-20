package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link EncoderBase#stop()}.
 */
public class EncoderBase_stop_3_STest {

    @Test
    public void testStop() {
        // Create a minimal concrete EncoderBase implementation.
        EncoderBase<String> encoder = new EncoderBase<String>() {
            @Override
            public byte[] encode(String event) {
                // Simple encoding – not relevant for the stop() test.
                return event.getBytes();
            }

            @Override
            public byte[] headerBytes() {
                // No header needed for this test.
                return new byte[0];
            }

            @Override
            public byte[] footerBytes() {
                // No footer needed for this test.
                return new byte[0];
            }
        };

        // Initially the encoder must not be started.
        assertFalse("Encoder should be stopped initially", encoder.isStarted());

        // Start the encoder and verify the state.
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // Stop the encoder and verify that it reports stopped.
        encoder.stop();
        assertFalse("Encoder should be stopped after stop()", encoder.isStarted());

        // Stopping again must leave the encoder in the stopped state and not throw.
        encoder.stop();
        assertFalse("Encoder should remain stopped after a second stop()", encoder.isStarted());
    }
}
