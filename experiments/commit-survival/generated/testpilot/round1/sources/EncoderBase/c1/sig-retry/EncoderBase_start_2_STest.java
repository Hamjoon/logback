package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * Tests the {@link EncoderBase#start()} method.
 */
public class EncoderBase_start_2_STest {

    /**
     * Simple concrete implementation of {@link EncoderBase} that allows us to
     * inject an {@link OutputStream} via the constructor.
     */
    private static class DummyEncoder extends EncoderBase<Object> {

        /**
         * Creates a new {@code DummyEncoder}. If {@code os} is non‑null it is
         * passed to the protected {@code setOutputStream} method of
         * {@link EncoderBase}.
         *
         * @param os the output stream to be used by the encoder, may be {@code null}
         */
        DummyEncoder(OutputStream os) {
            if (os != null) {
                // {@code setOutputStream} is protected in some Logback versions,
                // therefore we invoke it from within the subclass.
                setOutputStream(os);
            }
        }

        @Override
        public byte[] encode(Object event) {
            return new byte[0];
        }

        @Override
        public byte[] headerBytes() {
            return null;
        }

        @Override
        public byte[] footerBytes() {
            return null;
        }
    }

    /**
     * Verifies that {@code start()} sets the encoder to the started state
     * when a valid {@link OutputStream} is supplied, and that it does not
     * start the encoder when the output stream is missing.
     */
    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1. Encoder without an output stream must not start.
        // -----------------------------------------------------------------
        EncoderBase<Object> encoderWithoutStream = new DummyEncoder(null);
        encoderWithoutStream.start();
        assertFalse("Encoder should not be started when output stream is null",
                encoderWithoutStream.isStarted());

        // -----------------------------------------------------------------
        // 2. Encoder with a proper output stream must start successfully.
        // -----------------------------------------------------------------
        OutputStream baos = new ByteArrayOutputStream();
        EncoderBase<Object> encoderWithStream = new DummyEncoder(baos);
        encoderWithStream.start();
        assertTrue("Encoder should be started when a valid output stream is set",
                encoderWithStream.isStarted());
    }
}
