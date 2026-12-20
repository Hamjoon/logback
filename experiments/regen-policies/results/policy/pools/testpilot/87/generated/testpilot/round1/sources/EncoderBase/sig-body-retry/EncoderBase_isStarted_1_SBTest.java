package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncoderBase_isStarted_1_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete EncoderBase instance for String events.
        EncoderBase<String> encoder = new EncoderBase<String>() {
            @Override
            public byte[] encode(String event) {
                // Simple encoding implementation – not relevant for the test.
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

        // Initially the encoder should not be started.
        assertFalse("Encoder should be not started before start()", encoder.isStarted());

        // After calling start(), the encoder must report started.
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // After calling stop(), the encoder must report not started again.
        encoder.stop();
        assertFalse("Encoder should be not started after stop()", encoder.isStarted());
    }
}
