package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncoderBase_start_2_SBTest {

    // Minimal concrete implementation of the abstract EncoderBase
    private static class DummyEncoder extends EncoderBase<Object> {
        @Override
        public byte[] encode(Object event) {
            // No real encoding needed for this test
            return new byte[0];
        }
    }

    @Test
    public void testStart() {
        DummyEncoder encoder = new DummyEncoder();

        // Before start() the encoder must not be marked as started
        assertFalse("Encoder should not be started before start() is called", encoder.isStarted());

        // Invoke the method under test
        encoder.start();

        // After start() the encoder must report that it is started
        assertTrue("Encoder should be started after start() is called", encoder.isStarted());
    }
}
