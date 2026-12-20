package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class EncoderBase_stop_Test {

    private TestEncoder encoder;

    /**
     * Simple concrete encoder used only for the stop‑behavior test.
     */
    private static class TestEncoder extends EncoderBase<Object> {

        @Override
        public void start() {
            // Directly manipulate the protected field defined in EncoderBase.
            this.started = true;
        }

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

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder instance for each test.
        encoder = new TestEncoder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        encoder = null;
    }

    @Test
    void stopShouldResetStartedFlag() {
        // given: the encoder has been started
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder should be started after start()");
        // when: stop is invoked
        encoder.stop();
        // then: the started flag must be false
        assertFalse(encoder.isStarted(), "Encoder should not be started after stop()");
    }

    /**
     * Ensure that {@code stop()} does not throw and leaves the {@code started}
     * flag {@code false} when the encoder has never been started.
     */
    @Test
    void stopWhenNeverStartedLeavesFlagFalse() {
        // given: encoder has never been started; by default started == false
        assertFalse(encoder.isStarted(), "Encoder should be not started initially");
        // when/then: invoking stop must not throw and the flag stays false
        assertDoesNotThrow(() -> encoder.stop(), "stop() should not throw when encoder is not started");
        assertFalse(encoder.isStarted(), "Encoder should remain not started after stop()");
    }

    /**
     * Confirm that {@code stop()} is idempotent: calling it multiple times keeps
     * the {@code started} flag {@code false} and does not raise exceptions.
     */
    @Test
    void stopIsIdempotent() {
        // given: encoder is not started
        assertFalse(encoder.isStarted(), "Encoder should be not started initially");
        // when: stop is called the first time
        assertDoesNotThrow(() -> encoder.stop(), "First stop() should not throw");
        assertFalse(encoder.isStarted(), "Encoder should remain not started after first stop()");
        // and: stop is called a second time
        assertDoesNotThrow(() -> encoder.stop(), "Second stop() should not throw");
        assertFalse(encoder.isStarted(), "Encoder should remain not started after second stop()");
    }
}