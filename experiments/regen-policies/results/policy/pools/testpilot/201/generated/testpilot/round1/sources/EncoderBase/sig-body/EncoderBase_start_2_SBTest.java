package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncoderBase_start_2_SBTest {

    /**
     * Minimal concrete implementation of {@link EncoderBase} so that we can
     * instantiate it and invoke {@code start()}.
     */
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

        // before start the encoder must not be marked as started
        assertFalse("Encoder should not be started before start() is called", encoder.isStarted());

        // invoke the method under test
        encoder.start();

        // after start the internal flag must be true and isStarted() must reflect it
        assertTrue("Encoder should be started after start() is called", encoder.isStarted());
    }
}
