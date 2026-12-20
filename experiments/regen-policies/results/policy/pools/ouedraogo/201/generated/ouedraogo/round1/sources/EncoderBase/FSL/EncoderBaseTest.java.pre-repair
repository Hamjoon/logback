package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class EncoderBaseTest {

    /**
     * Minimal concrete implementation of {@link EncoderBase} so that we can
     * instantiate the abstract class and exercise its behaviour.
     */
    private static class DummyEncoder extends EncoderBase<Object> {
        @Override
        public byte[] headerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] encode(Object event) {
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            return new byte[0];
        }
    }

    private DummyEncoder encoder;

    @Before
    public void setUp() {
        encoder = new DummyEncoder();
    }

    @Test
    public void defaultStartedFlagIsFalse() {
        // freshly created encoder must not be started
        assertFalse("Encoder should not be started after construction", encoder.isStarted());
    }

    @Test
    public void startSetsStartedFlag() {
        encoder.start();
        assertTrue("Encoder.start() must set started flag to true", encoder.isStarted());

        // starting again must keep the flag true (idempotent)
        encoder.start();
        assertTrue("Encoder.start() called twice should still be true", encoder.isStarted());
    }

    @Test
    public void stopClearsStartedFlag() {
        // first start to make sure we are in a true state
        encoder.start();
        assertTrue(encoder.isStarted());

        encoder.stop();
        assertFalse("Encoder.stop() must set started flag to false", encoder.isStarted());

        // stopping again must keep the flag false (idempotent)
        encoder.stop();
        assertFalse("Encoder.stop() called twice should still be false", encoder.isStarted());
    }

    @Test
    public void startAndStopSequence() {
        // sequence: start → stop → start → stop
        encoder.start();
        assertTrue(encoder.isStarted());

        encoder.stop();
        assertFalse(encoder.isStarted());

        encoder.start();
        assertTrue(encoder.isStarted());

        encoder.stop();
        assertFalse(encoder.isStarted());
    }

    @Test
    public void contextAwareMethodsDelegateCorrectly() {
        // Context is a concrete class in the library; we can safely mock it.
        Context mockContext = Mockito.mock(Context.class);

        // setContext should store the reference and getContext should return it.
        encoder.setContext(mockContext);
        assertSame("getContext must return the same instance passed to setContext",
                mockContext, encoder.getContext());

        // The default ContextAwareBase implementation returns a non‑null StatusManager.
        // We only verify that the call does not throw and returns an object.
        assertNotNull("getStatusManager should never return null", encoder.getStatusManager());

        // Adding a status/info/warn/error should not throw any exception.
        // We use simple strings; the implementation in ContextAwareBase simply forwards to the StatusManager.
        encoder.addInfo("info message");
        encoder.addWarn("warn message");
        encoder.addError("error message");
        encoder.addInfo("info with exception", new RuntimeException("test"));
        encoder.addWarn("warn with exception", new IllegalStateException("test"));
        encoder.addError("error with exception", new IllegalArgumentException("test"));
    }

    @Test
    public void declaredOriginIsNotNullAfterConstruction() {
        // ContextAwareBase stores the origin object (the concrete subclass instance).
        // The protected method getDeclaredOrigin() should return the same instance we created.
        Object origin = encoder.getDeclaredOrigin();
        assertSame("Declared origin must be the encoder instance itself", encoder, origin);
    }
}
