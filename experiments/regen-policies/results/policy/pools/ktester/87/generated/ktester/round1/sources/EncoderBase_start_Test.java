package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class EncoderBase_start_Test {

    private TestEncoder encoder;

    /**
     * Minimal concrete implementation of {@link EncoderBase} for testing purposes.
     * Only the abstract methods are implemented, because the tests focus on the
     * {@code start()} lifecycle logic.
     */
    private static class TestEncoder extends EncoderBase<Object> {

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void stop() {
            // No‑op for this test – we only care about start().
        }

        @Override
        public byte[] headerBytes() {
            // Return an empty header – the content is irrelevant for the start() tests.
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            // Return an empty footer – the content is irrelevant for the start() tests.
            return new byte[0];
        }

        @Override
        public byte[] encode(Object event) {
            // Simple stub implementation – encoding is not relevant for the start() tests.
            return new byte[0];
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        encoder = new TestEncoder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but keeps the pattern clear.
        encoder = null;
    }

    @Test
    void start_shouldMarkEncoderAsStarted() {
        // Given: a freshly created encoder (started == false by default)
        Assertions.assertFalse(encoder.isStarted(), "Encoder should not be started before calling start()");
        // When: start() is invoked
        encoder.start();
        // Then: the encoder reports it is started
        assertTrue(encoder.isStarted(), "Encoder should be started after calling start()");
    }

    /**
     * Verify that a newly created encoder is not started.
     */
    @Test
    void start_initialState_isNotStarted() {
        // Given: a freshly created encoder (started == false by default)
        assertFalse(encoder.isStarted(), "Encoder should not be started before calling start()");
    }

    /**
     * Verify that a single call to {@code start()} sets the {@code started} flag to {@code true}.
     */
    @Test
    void start_once_setsStartedFlag() {
        // When: start() is invoked once
        encoder.start();
        // Then: the encoder reports it is started
        assertTrue(encoder.isStarted(), "Encoder should be started after calling start()");
    }

    /**
     * Verify that repeated calls to {@code start()} leave the {@code started} flag true
     * and do not throw any exception.
     */
    @Test
    void start_multipleCalls_flagRemainsTrueAndNoException() {
        // When: start() is invoked multiple times
        for (int i = 0; i < 5; i++) {
            // should be idempotent
            encoder.start();
        }
        // Then: the encoder is still started
        assertTrue(encoder.isStarted(), "Encoder should remain started after multiple start() calls");
        // And: no exception was thrown (the test would fail automatically if one occurred)
    }
}
