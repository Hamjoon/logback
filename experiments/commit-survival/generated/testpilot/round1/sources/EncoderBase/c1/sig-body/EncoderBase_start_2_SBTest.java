package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncoderBase_start_2_SBTest {

    // A minimal concrete implementation of EncoderBase to allow instantiation.
    private static class DummyEncoder extends EncoderBase<Object> {
        @Override
        public byte[] encode(Object event) {
            return new byte[0];
        }

        @Override
        public byte[] headerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            return new byte[0];
        }
    }

    @Test
    public void testStart() {
        DummyEncoder encoder = new DummyEncoder();

        // Before start() the encoder must not be marked as started.
        assertFalse("Encoder should not be started initially", encoder.isStarted());

        // Invoke start() and verify the started flag is set.
        encoder.start();
        assertTrue("Encoder should be started after calling start()", encoder.isStarted());

        // Calling start() again must leave the encoder in the started state (idempotent).
        encoder.start();
        assertTrue("Encoder should remain started after a second start()", encoder.isStarted());
    }
}
