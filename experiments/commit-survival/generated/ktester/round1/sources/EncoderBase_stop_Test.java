package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class EncoderBase_stop_Test {

    private TestEncoder encoder;

    /**
     * A tiny concrete subclass of {@link EncoderBase} used only for testing.
     */
    private static class TestEncoder extends EncoderBase<String> {

        @Override
        public void start() {
            // The real EncoderBase does not implement start(); we simply set the flag.
            this.started = true;
        }

        @Override
        public boolean isStarted() {
            return this.started;
        }

        // The Encoder interface requires an encode method; it is irrelevant for this test.
        @Override
        public byte[] encode(String event) {
            return new byte[0];
        }

        // Header/footer are also required by the interface but not needed here.
        @Override
        public byte[] headerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            return new byte[0];
        }
    }

    /**
     * Subclass that adds an auxiliary flag to verify that {@code stop()} does not touch it.
     */
    private static class AuxStateEncoder extends TestEncoder {

        private boolean auxFlag = false;

        @Override
        public void start() {
            super.start();
            // extra state set only on start()
            auxFlag = true;
        }

        public boolean isAuxFlagSet() {
            return auxFlag;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        encoder = new TestEncoder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        encoder = null;
    }

    private static Stream<Arguments> startStateProvider() {
        return Stream.of(Arguments.of(true, "started"), Arguments.of(false, "not started"));
    }

    @Test
    void stopShouldResetStartedFlagWhenEncoderWasStarted() {
        // given: the encoder has been started
        encoder.start();
        assertTrue(encoder.isStarted(), "Pre‑condition: encoder must be started");
        // when: stop is invoked
        encoder.stop();
        // then: the started flag is cleared
        assertFalse(encoder.isStarted(), "Encoder should report not started after stop()");
    }

    @Test
    void stopShouldLeaveStartedFlagFalseWhenEncoderWasNeverStarted() {
        // given: encoder has never been started (default false)
        assertFalse(encoder.isStarted(), "Pre‑condition: encoder must be not started");
        // when: stop is invoked
        encoder.stop();
        // then: the flag remains false
        assertFalse(encoder.isStarted(), "Encoder should still report not started after stop()");
    }

    @Test
    void stopIsIdempotentWhenCalledTwiceConsecutively() {
        // given: encoder is started
        encoder.start();
        assertTrue(encoder.isStarted(), "Pre‑condition: encoder must be started");
        // when: stop once
        encoder.stop();
        assertFalse(encoder.isStarted(), "After first stop() the encoder must not be started");
        // and when: stop again
        encoder.stop();
        // then: still not started and no exception thrown
        assertFalse(encoder.isStarted(), "After second stop() the encoder must still not be started");
    }

    @Test
    void startStopToggleWorksMultipleTimes() {
        // 1st start
        encoder.start();
        assertTrue(encoder.isStarted(), "After first start() should be started");
        // 1st stop
        encoder.stop();
        assertFalse(encoder.isStarted(), "After first stop() should not be started");
        // 2nd start
        encoder.start();
        assertTrue(encoder.isStarted(), "After second start() should be started");
        // 2nd stop
        encoder.stop();
        assertFalse(encoder.isStarted(), "After second stop() should not be started");
    }

    @Test
    void stopDoesNotAffectSubclassExtraState() {
        // Use a subclass that tracks an auxiliary flag.
        AuxStateEncoder auxEncoder = new AuxStateEncoder();
        // Start – this sets both the started flag and auxFlag.
        auxEncoder.start();
        assertTrue(auxEncoder.isStarted(), "Aux encoder must be started after start()");
        assertTrue(auxEncoder.isAuxFlagSet(), "Aux flag must be true after start()");
        // Stop – should only clear the started flag.
        auxEncoder.stop();
        assertFalse(auxEncoder.isStarted(), "Aux encoder must not be started after stop()");
        assertTrue(auxEncoder.isAuxFlagSet(), "Aux flag must remain true after stop()");
    }

    @Test
    void stopOnFreshInstanceDoesNotThrowAndLeavesFlagFalse() {
        // Fresh instance is already created in @BeforeEach as `encoder`.
        assertFalse(encoder.isStarted(), "Pre‑condition: freshly created encoder must not be started");
        // When: stop is called without a prior start()
        assertDoesNotThrow(() -> encoder.stop(), "stop() should not throw even if encoder was never started");
        // Then: flag stays false
        assertFalse(encoder.isStarted(), "Encoder should still report not started after stop()");
    }

    @ParameterizedTest(name = "stop should result in isStarted()==false when encoder was {1}")
    @MethodSource("startStateProvider")
    void stopResetsStartedFlagRegardlessOfInitialState(boolean initiallyStarted, String description) {
        // Setup according to the parameter
        if (initiallyStarted) {
            encoder.start();
            assertTrue(encoder.isStarted(), "Pre‑condition: encoder must be started");
        } else {
            assertFalse(encoder.isStarted(), "Pre‑condition: encoder must not be started");
        }
        // Act
        encoder.stop();
        // Assert
        assertFalse(encoder.isStarted(), "After stop() the encoder must report not started regardless of initial state");
    }
}