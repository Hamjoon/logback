package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.OutputStream;

public class EncoderBase_stop_3_STest {

    @Test
    public void testStop() {
        // Create a minimal concrete EncoderBase instance
        EncoderBase<String> encoder = new EncoderBase<String>() {
            @Override
            public void doEncode(String event) throws IOException {
                // no‑op
            }

            @Override
            public void close() throws IOException {
                // no‑op
            }

            @Override
            public void init(OutputStream os) throws IOException {
                // no‑op
            }

            @Override
            public byte[] headerBytes() {
                return new byte[0];
            }

            @Override
            public byte[] footerBytes() {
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

        // Calling stop() again must leave the encoder in the stopped state without error
        encoder.stop();
        assertFalse("Encoder should remain stopped after a second stop()", encoder.isStarted());
    }
}
