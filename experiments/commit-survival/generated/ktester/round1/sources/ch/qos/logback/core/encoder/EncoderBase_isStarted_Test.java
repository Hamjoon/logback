package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class EncoderBase_isStarted_Test {

    private TestEncoder encoder;

    /**
     * Simple concrete subclass of {@link EncoderBase} used only for testing.
     */
    private static class TestEncoder extends EncoderBase<Object> {

        @Override
        public void start() {
            // The real implementation would contain more logic;
            // for the test we only need to toggle the flag.
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

        @Override
        public byte[] encode(Object event) {
            // Not needed for the current tests.
            return new byte[0];
        }

        @Override
        public byte[] headerBytes() {
            // Not needed for the current tests.
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            // Not needed for the current tests.
            return new byte[0];
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        encoder = new TestEncoder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify the reference; helps GC in larger test suites.
        encoder = null;
    }

    /**
     * Supplies test data: a {@link Scenario} together with the expected result
     * of {@code isStarted()} after the scenario has been applied.
     */
//     private static Stream<org.junit.jupiter.params.provider.Arguments> scenarioProvider() {
//         return Stream.of(Arguments.of(Scenario.NONE, false, "A newly created EncoderBase instance should not be started."), Arguments.of(Scenario.START, true, "After invoking start() the encoder must report started."), Arguments.of(Scenario.START_STOP, false, "After start() followed by stop() the encoder must report not started."));
//     }

    @Test
    void whenCreated_thenIsStartedReturnsFalse() {
        // given – a newly created encoder (handled in @BeforeEach)
        // when
        boolean result = encoder.isStarted();
        // then
        assertFalse(result, "A newly constructed EncoderBase should not be started.");
    }

    @Test
    void afterStart_thenIsStartedReturnsTrue() {
        // given – encoder is freshly created (started == false)
        // when
        encoder.start();
        // then
        assertTrue(encoder.isStarted(), "EncoderBase should report started after start() is called.");
    }

    @Test
    void afterStartAndStop_thenIsStartedReturnsFalse() {
        // given – encoder has been started
        encoder.start();
        assertTrue(encoder.isStarted(), "Pre‑condition failed: encoder should be started.");
        // when
        encoder.stop();
        // then
        assertFalse(encoder.isStarted(), "EncoderBase should report not started after stop() is called.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("scenarioProvider")
//     void parameterised_isStarted_behaviour(Scenario scenario, boolean expected, String description) {
        // given – encoder is freshly created (handled by @BeforeEach)
        // when – apply the scenario
        switch(scenario) {
            case START:
                encoder.start();
                break;
            case START_STOP:
                encoder.start();
                encoder.stop();
                break;
            case NONE:
                // no action
                break;
        }
        // then – verify the flag matches expectation
        assertEquals(expected, encoder.isStarted(), () -> "Scenario '" + scenario + "': " + description);
    }
}