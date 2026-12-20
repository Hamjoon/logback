package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;

public class EncoderBase_stop_3_SBTest {

    /**
     * Minimal concrete EncoderBase implementation needed for testing.
     */
    private static class TestEncoder extends EncoderBase<String> {
        @Override
        public byte[] encode(String event) {
            // No actual encoding needed for this test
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
    }

    @Test
    public void testStop() {
        TestEncoder encoder = new TestEncoder();

        // start the encoder so that the internal 'started' flag becomes true
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // invoke the method under test
        encoder.stop();

        // verify that the 'started' flag has been cleared
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }
}
