package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class EncoderBase_isStarted_1_SBTest {

    // Minimal concrete implementation of EncoderBase for testing purposes.
    private static class TestEncoder extends EncoderBase<String> {

        @Override
        protected void startInternal() {
            // No special start logic needed for the test.
        }

        @Override
        protected void stopInternal() {
            // No special stop logic needed for the test.
        }

        @Override
        public void doEncode(String event) throws IOException {
            // No encoding needed for the test.
        }

        @Override
        public void close() throws IOException {
            // No resources to close for the test.
        }

        @Override
        public byte[] headerBytes() {
            // No header needed for the test.
            return null;
        }

        @Override
        public byte[] footerBytes() {
            // No footer needed for the test.
            return null;
        }
    }

    @Test
    public void testIsStarted() {
        TestEncoder encoder = new TestEncoder();

        // Initially the encoder must not be started.
        assertFalse("Encoder should be not started before start()", encoder.isStarted());

        // After invoking start(), the encoder should report started.
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // After invoking stop(), the encoder should report not started again.
        encoder.stop();
        assertFalse("Encoder should be not started after stop()", encoder.isStarted());
    }
}
