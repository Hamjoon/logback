package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class EncoderBase_isStarted_Test {

    private TestEncoder encoder;

    /**
     * Simple concrete encoder used only for testing {@code isStarted()}.
     */
    private static class TestEncoder extends EncoderBase<Object> {

        @Override
        public void start() {
            // Mimic the usual contract: mark the component as started.
            this.started = true;
        }

        @Override
        public void stop() {
            // Mimic the usual contract: mark the component as stopped.
            this.started = false;
        }

        // The remaining methods of the {@link Encoder} interface are not needed
        // for this test, so they are left with trivial implementations.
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
        // Create a fresh instance for each test to avoid state leakage.
        encoder = new TestEncoder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but keeps the
        // pattern consistent with the template.
        encoder = null;
    }

    /**
     * Provides a stream of arguments describing a sequence of operations
     * and the expected {@code isStarted()} result after the sequence.
     *
     * Each {@code Object[]} contains:
     * <ul>
     *   <li>Runnable[] – actions to perform on the encoder in order</li>
     *   <li>boolean – the expected result of {@code isStarted()}</li>
     *   <li>String – a short description for the test case</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> startStopSequences() {
        return Stream.of(// Idempotent start: start() called twice, should stay true
        org.junit.jupiter.params.provider.Arguments.of(// placeholders, will be replaced below
        new Runnable[] { () -> {
        }, () -> {
        } }, true, "Two consecutive start() calls should keep the encoder started"), // Idempotent stop: start once, stop twice, should stay false
        org.junit.jupiter.params.provider.Arguments.of(new Runnable[] { () -> {
        }, () -> {
        } }, false, "Two consecutive stop() calls after a start should keep the encoder stopped"), // start → stop → start : final state should be true
        org.junit.jupiter.params.provider.Arguments.of(new Runnable[] { () -> {
        }, () -> {
        }, () -> {
        } }, true, "Sequence start(), stop(), start() should end with encoder started"));
    }

    @Test
    void isStarted_ShouldReturnFalse_ByDefault() {
        // GIVEN – a newly constructed encoder (setup in @BeforeEach)
        // WHEN
        boolean result = encoder.isStarted();
        // THEN
        assertFalse(result, "Encoder should not be started before start() is called");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // GIVEN
        // start the encoder, which sets started = true
        encoder.start();
        // WHEN
        boolean result = encoder.isStarted();
        // THEN
        assertTrue(result, "Encoder should report started after start() is invoked");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // GIVEN
        // first start it
        encoder.start();
        // then stop it, which sets started = false
        encoder.stop();
        // WHEN
        boolean result = encoder.isStarted();
        // THEN
        assertFalse(result, "Encoder should report not started after stop() is invoked");
    }

    @Test
    void isStarted_ShouldReturnFalse_WhenStopCalledWithoutStart() {
        // GIVEN – a fresh encoder that has never been started
        // stop without a prior start
        encoder.stop();
        // WHEN
        boolean result = encoder.isStarted();
        // THEN
        assertFalse(result, "Calling stop() on a never‑started encoder must leave isStarted() false");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("startStopSequences")
    void isStarted_ShouldRespectRepeatedStartStopCycles(Runnable[] actions, boolean expected, String description) {
        // GIVEN – a fresh encoder (already created by @BeforeEach)
        // Build the concrete actions for each test case
        // The placeholder array length tells us how many steps we need.
        // We'll replace each placeholder with the appropriate call.
        for (int i = 0; i < actions.length; i++) {
            final int idx = i;
            actions[i] = () -> {
                // Map index to concrete operation:
                // 0 -> start()
                // 1 -> stop()
                // 2 -> start()
                // 3+ -> start() (fallback)
                switch(idx) {
                    case 0:
                        encoder.start();
                        break;
                    case 1:
                        encoder.stop();
                        break;
                    case 2:
                        encoder.start();
                        break;
                    default:
                        encoder.start();
                }
            };
        }
        // WHEN – execute the sequence
        for (Runnable action : actions) {
            action.run();
        }
        // THEN – verify final state
        assertEquals(expected, encoder.isStarted(), () -> "After sequence: " + description);
    }
}
