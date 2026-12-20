package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link EncoderBase#isStarted()}.
 */
public class EncoderBase_isStarted_1_STest {

    /**
     * Verify that {@code isStarted()} reflects the lifecycle state of the encoder.
     */
    @Test
    public void testIsStarted() {
        // Create a minimal concrete EncoderBase implementation.
        class DummyEncoder extends EncoderBase<Object> {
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

            @Override
            protected void startInternal() {
                // No‑op for the test.
            }

            @Override
            protected void stopInternal() {
                // No‑op for the test.
            }
        }

        EncoderBase<Object> encoder = new DummyEncoder();

        // Initially the encoder must not be started.
        assertFalse("Encoder should be not started before start()", encoder.isStarted());

        // After invoking start(), isStarted() must return true.
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // After invoking stop(), isStarted() must return false again.
        encoder.stop();
        assertFalse("Encoder should be not started after stop()", encoder.isStarted());

        // Additionally, demonstrate Hamcrest usage (optional).
        encoder.start();
        assertThat("Encoder should be started (Hamcrest)", encoder.isStarted(), Matchers.is(true));
    }
}
