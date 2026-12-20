package ch.qos.logback.core.encoder;

import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EncoderBase#isStarted()}.
 */
public class EncoderBase_isStarted_1_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete EncoderBase implementation for testing.
        EncoderBase<String> encoder = new EncoderBase<String>() {
            @Override
            public byte[] encode(String event) {
                return event.getBytes();
            }

            @Override
            public byte[] headerBytes() {
                // No header needed for this test.
                return new byte[0];
            }

            @Override
            public byte[] footerBytes() {
                // No footer needed for this test.
                return new byte[0];
            }
        };

        // Initially the encoder must not be started.
        assertThat("Encoder should be not started before start()", encoder.isStarted(),
                Matchers.is(false));

        // After calling start(), the encoder should report started.
        encoder.start();
        assertThat("Encoder should be started after start()", encoder.isStarted(),
                Matchers.is(true));

        // After calling stop(), the encoder should report not started again.
        encoder.stop();
        assertThat("Encoder should be not started after stop()", encoder.isStarted(),
                Matchers.is(false));
    }
}
