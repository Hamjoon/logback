package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;

public class EncoderBase_start_2_STest {

    @Test
    public void testStart() {
        // Create a minimal concrete EncoderBase implementation
        EncoderBase<Object> encoder = new EncoderBase<Object>() {
            @Override
            public byte[] encode(Object event) {
                return new byte[0];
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

        // Before start the encoder must not be marked as started
        assertFalse("Encoder should not be started initially", encoder.isStarted());

        // Invoke start and verify the state changes to started
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // Invoking start again must leave the encoder in the started state
        encoder.start();
        assertTrue("Encoder should remain started after a second start()", encoder.isStarted());
    }
}
