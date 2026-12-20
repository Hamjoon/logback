package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;

public class EncoderBase_isStarted_1_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete EncoderBase instance
        EncoderBase<String> encoder = new EncoderBase<String>() {
            @Override
            public void doEncode(String event) {
                // no‑op for test
            }

            @Override
            public void close() {
                // no‑op for test
            }

            @Override
            public byte[] headerBytes() {
                // no header needed for the test
                return new byte[0];
            }

            @Override
            public byte[] footerBytes() {
                // no footer needed for the test
                return new byte[0];
            }
        };

        // Initially the encoder must not be started
        assertFalse("Encoder should not be started before start()", encoder.isStarted());

        // After invoking start(), the encoder must report started
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // After invoking stop(), the encoder must report not started again
        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }
}
