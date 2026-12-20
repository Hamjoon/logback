package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * Tests the {@link EncoderBase#start()} method.
 */
public class EncoderBase_start_2_STest {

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
        EncoderBase<Object> encoderWithoutStream = new EncoderBase<Object>() {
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
        };
        // No output stream is set here.
        encoderWithoutStream.start();
        assertFalse("Encoder should not be started when output stream is null",
                encoderWithoutStream.isStarted());

        // -----------------------------------------------------------------
        // 2. Encoder with a proper output stream must start successfully.
        // -----------------------------------------------------------------
        EncoderBase<Object> encoderWithStream = new EncoderBase<Object>() {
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
        };
        OutputStream baos = new ByteArrayOutputStream();
        encoderWithStream.setOutputStream(baos);
        encoderWithStream.start();
        assertTrue("Encoder should be started when a valid output stream is set",
                encoderWithStream.isStarted());
    }
}
