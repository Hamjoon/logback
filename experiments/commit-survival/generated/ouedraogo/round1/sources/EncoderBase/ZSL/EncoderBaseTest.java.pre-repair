package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link EncoderBase}.
 *
 * <p>The abstract {@code EncoderBase} class only provides lifecycle handling
 * (start/stop) and a query method {@code isStarted()}.  To test these
 * behaviours we need a concrete implementation.  The nested {@code DummyEncoder}
 * supplies trivial implementations of the abstract {@code Encoder} methods so
 * that an instance of {@code EncoderBase} can be exercised without relying on
 * any external library code.</p>
 */
public class EncoderBaseTest {

    /**
     * Minimal concrete encoder used solely for exercising the {@code EncoderBase}
     * lifecycle methods.  All encoding‑related methods return empty byte arrays.
     */
    private static class DummyEncoder extends EncoderBase<String> {

        @Override
        public byte[] headerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] encode(String event) {
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            return new byte[0];
        }
    }

    /**
     * Verify that a freshly constructed encoder reports not started.
     */
    @Test
    public void testInitialStateIsNotStarted() {
        EncoderBase<String> encoder = new DummyEncoder();
        assertFalse("Encoder should not be started immediately after construction", encoder.isStarted());
    }

    /**
     * Verify that {@code start()} sets the started flag to {@code true}.
     */
    @Test
    public void testStartSetsStartedTrue() {
        EncoderBase<String> encoder = new DummyEncoder();
        encoder.start();
        assertTrue("Encoder should be started after calling start()", encoder.isStarted());
    }

    /**
     * Verify that {@code stop()} clears the started flag.
     */
    @Test
    public void testStopClearsStartedFlag() {
        EncoderBase<String> encoder = new DummyEncoder();
        encoder.start(); // first start it
        encoder.stop();
        assertFalse("Encoder should not be started after calling stop()", encoder.isStarted());
    }

    /**
     * Starting an already‑started encoder must leave the flag {@code true}
     * (idempotent behaviour).
     */
    @Test
    public void testStartIsIdempotent() {
        EncoderBase<String> encoder = new DummyEncoder();
        encoder.start();
        encoder.start(); // second call should have no adverse effect
        assertTrue("Encoder should remain started after a second start()", encoder.isStarted());
    }

    /**
     * Stopping an already‑stopped encoder must leave the flag {@code false}
     * (idempotent behaviour).
     */
    @Test
    public void testStopIsIdempotent() {
        EncoderBase<String> encoder = new DummyEncoder();
        encoder.stop(); // stop without a prior start
        assertFalse("Encoder should remain not started after stop() when it was never started", encoder.isStarted());

        // also verify after a proper start/stop cycle
        encoder.start();
        encoder.stop();
        encoder.stop(); // second stop
        assertFalse("Encoder should remain not started after a second stop()", encoder.isStarted());
    }

    /**
     * Verify that a start/stop cycle can be repeated multiple times without
     * corrupting the internal state.
     */
    @Test
    public void testMultipleStartStopCycles() {
        EncoderBase<String> encoder = new DummyEncoder();

        for (int i = 0; i < 5; i++) {
            encoder.start();
            assertTrue("Cycle " + i + ": encoder should be started after start()", encoder.isStarted());

            encoder.stop();
            assertFalse("Cycle " + i + ": encoder should be stopped after stop()", encoder.isStarted());
        }
    }

    /**
     * Ensure that the other {@code Encoder} methods can be called without
     * throwing exceptions, even though they are not the focus of this test.
     */
    @Test
    public void testOtherEncoderMethodsDoNotThrow() {
        EncoderBase<String> encoder = new DummyEncoder();

        // These methods are simple and return empty arrays; we just verify the contract.
        assertThat("headerBytes should never be null", encoder.headerBytes(), is(notNullValue()));
        assertThat("footerBytes should never be null", encoder.footerBytes(), is(notNullValue()));
        assertThat("encode should never be null", encoder.encode("any event"), is(notNullValue()));
    }
}
