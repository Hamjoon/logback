package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link EncoderBase#start()} method.
 */
public class EncoderBase_start_2_SBTest {

    /**
     * Verifies that invoking {@code start()} on an {@link EncoderBase}
     * implementation sets the internal {@code started} flag to {@code true}
     * (i.e. {@link EncoderBase#isStarted()} returns {@code true}).
     */
    @Test
    public void testStart() {
        // Create a minimal concrete EncoderBase implementation.
        EncoderBase<String> encoder = new EncoderBase<String>() {
            @Override
            public byte[] encode(String event) {
                return new byte[0];
            }

            @Override
            public void close() {
                // no‑op
            }

            @Override
            public void init(java.io.OutputStream os) {
                // no‑op
            }

            @Override
            public byte[] headerBytes() {
                // no‑op header
                return new byte[0];
            }

            @Override
            public byte[] footerBytes() {
                // no‑op footer
                return new byte[0];
            }
        };

        // Pre‑condition: the encoder must not be started.
        assertFalse("Encoder should be not started before start()", encoder.isStarted());

        // Exercise the method under test.
        encoder.start();

        // Verify that the started flag is now true.
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // Additionally, demonstrate Hamcrest usage as an alternative assertion style.
        assertThat("Encoder started flag via Hamcrest", encoder.isStarted(), Matchers.is(true));
    }
}
