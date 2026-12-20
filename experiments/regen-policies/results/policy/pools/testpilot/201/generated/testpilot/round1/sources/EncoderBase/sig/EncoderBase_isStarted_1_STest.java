package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link EncoderBase#isStarted()}.
 */
public class EncoderBase_isStarted_1_STest {

    // Minimal concrete implementation of EncoderBase for testing purposes.
    private static class TestEncoder extends EncoderBase<Object> {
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

        @Override
        protected void startInternal() {
            // No-op for test
        }

        @Override
        protected void stopInternal() {
            // No-op for test
        }
    }

    @Test
    public void testIsStarted() {
        TestEncoder encoder = new TestEncoder();

        // Initially the encoder should not be started.
        assertThat("Encoder should be not started before start()", encoder.isStarted(),
                Matchers.is(false));

        // After invoking start(), the encoder must report started.
        encoder.start();
        assertThat("Encoder should be started after start()", encoder.isStarted(),
                Matchers.is(true));

        // After invoking stop(), the encoder must report not started again.
        encoder.stop();
        assertThat("Encoder should be not started after stop()", encoder.isStarted(),
                Matchers.is(false));
    }
}
