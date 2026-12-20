package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncoderBase_stop_3_SBTest {

    // Minimal concrete implementation of EncoderBase for testing purposes
    private static class DummyEncoder extends EncoderBase<String> {
        @Override
        public byte[] encode(String event) {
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
    public void testStop() {
        DummyEncoder encoder = new DummyEncoder();

        // Initially the encoder should not be started
        assertFalse("Encoder should be stopped before start()", encoder.isStarted());

        // Start the encoder and verify the state
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // Invoke stop() and verify that the started flag is cleared
        encoder.stop();
        assertFalse("Encoder should be stopped after stop()", encoder.isStarted());
    }
}
