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

/**
 * Comprehensive JUnit‑4 test suite for {@link EncoderBase}.
 *
 * The tests focus on the life‑cycle methods inherited from {@link LifeCycle}
 * and the {@code started} flag handling provided by {@link EncoderBase}.
 *
 * A minimal concrete implementation {@code DummyEncoder} is declared inside the test
 * file because {@code EncoderBase} is abstract (it requires {@code encode},
 * {@code headerBytes} and {@code footerBytes}). This subclass does **not**
 * add any behaviour – it merely satisfies the compiler so that the inherited
 * functionality can be exercised.
 */
public class EncoderBaseTest {

    /**
     * Minimal concrete subclass of {@link EncoderBase}.  It returns empty
     * byte arrays for the three {@link Encoder} methods – the actual content
     * is irrelevant for the life‑cycle tests.
     */
    private static class DummyEncoder extends EncoderBase<String> {
        @Override
        public byte[] headerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] encode(String event) {
            return event == null ? new byte[0] : event.getBytes();
        }

        @Override
        public byte[] footerBytes() {
            return new byte[0];
        }
    }

    /**
     * Verify that a newly created encoder is **not** started.
     */
    @Test
    public void newlyCreatedEncoder_isNotStarted() {
        EncoderBase<String> encoder = new DummyEncoder();
        assertFalse("Encoder should be stopped after construction", encoder.isStarted());
    }

    /**
     * Verify that {@code start()} sets the internal flag to {@code true}
     * and that {@code isStarted()} reflects this change.
     */
    @Test
    public void start_setsStartedFlag() {
        EncoderBase<String> encoder = new DummyEncoder();

        encoder.start();                     // first start
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // calling start() again must keep the flag true (idempotent)
        encoder.start();
        assertTrue("Encoder should stay started after a second start()", encoder.isStarted());
    }

    /**
     * Verify that {@code stop()} clears the flag and that {@code isStarted()}
     * reflects the stopped state.
     */
    @Test
    public void stop_clearsStartedFlag() {
        EncoderBase<String> encoder = new DummyEncoder();

        // start first so that we have a known true state
        encoder.start();
        assertTrue("Pre‑condition: encoder must be started", encoder.isStarted());

        encoder.stop();                      // first stop
        assertFalse("Encoder should be stopped after stop()", encoder.isStarted());

        // calling stop() again must keep the flag false (idempotent)
        encoder.stop();
        assertFalse("Encoder should stay stopped after a second stop()", encoder.isStarted());
    }

    /**
     * A combined life‑cycle scenario: start → stop → start → stop.
     * This ensures that the flag toggles correctly across multiple transitions.
     */
    @Test
    public void lifecycle_multipleTransitions_behaveCorrectly() {
        EncoderBase<String> encoder = new DummyEncoder();

        // 1st start
        encoder.start();
        assertTrue(encoder.isStarted());

        // 1st stop
        encoder.stop();
        assertFalse(encoder.isStarted());

        // 2nd start
        encoder.start();
        assertTrue(encoder.isStarted());

        // 2nd stop
        encoder.stop();
        assertFalse(encoder.isStarted());
    }

    /**
     * Ensure that the concrete methods inherited from {@link ContextAwareBase}
     * (like {@code setContext} / {@code getContext}) do not interfere with the
     * life‑cycle flag.  This test is not about the logging framework itself,
     * but it confirms that the object remains usable after a context is set.
     */
    @Test
    public void setContextDoesNotAffectStartedFlag() {
        EncoderBase<String> encoder = new DummyEncoder();

        // The Context class is part of the library; we can instantiate it directly.
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public StatusManager getStatusManager() { return null; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
        };

        // Initially stopped
        assertFalse(encoder.isStarted());

        // Set a context – should not start the encoder
        encoder.setContext(dummyContext);
        assertFalse("Setting a context must not start the encoder", encoder.isStarted());

        // Normal start/stop should still work
        encoder.start();
        assertTrue(encoder.isStarted());
        encoder.stop();
        assertFalse(encoder.isStarted());
    }
}
