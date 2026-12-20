package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_setResetResistant_Test {

    @Mock
    private PrintStream mockPrintStream;

    private TestListener listener;

    /**
     * Simple concrete implementation of the abstract base class used only for testing.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream printStream;

        TestListener(PrintStream printStream) {
            this.printStream = printStream;
        }

        @Override
        protected PrintStream getPrintStream() {
            return printStream;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        listener = new TestListener(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps GC in long test suites.
        listener = null;
    }

    /**
     * Provides test data extracted from the JSON specification.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>A {@code boolean[]} describing the sequence of values passed to {@code setResetResistant}</li>
     *   <li>The expected result of {@code isResetResistant()} after the last call</li>
     *   <li>A short description used only for readability in the test name</li>
     * </ul>
     */
    private static Stream<Arguments> resetResistantScenarios() {
        return Stream.of(// default – no setter invocation (handled separately)
        Arguments.of(new boolean[] {}, false, "default value false"), // single‑value cases
        Arguments.of(new boolean[] { true }, true, "set true once"), Arguments.of(new boolean[] { false }, false, "set false once"), // mixed sequence: true then false
        Arguments.of(new boolean[] { true, false }, false, "true then false → final false"), // idempotent false
        Arguments.of(new boolean[] { false, false }, false, "false twice → still false"), // idempotent true
        Arguments.of(new boolean[] { true, true }, true, "true twice → still true"));
    }

    @Test
    void setResetResistant_true_shouldMakeListenerResetResistant() {
        // given
        assertFalse(listener.isResetResistant(), "Pre‑condition: listener should not be reset‑resistant");
        // when
        listener.setResetResistant(true);
        // then
        assertTrue(listener.isResetResistant(), "Listener should report reset‑resistant after setting true");
    }

    @Test
    void setResetResistant_false_shouldMakeListenerNotResetResistant() {
        // given
        // make it true first
        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant(), "Pre‑condition: listener should be reset‑resistant");
        // when
        listener.setResetResistant(false);
        // then
        assertFalse(listener.isResetResistant(), "Listener should report not reset‑resistant after setting false");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("resetResistantScenarios")
    void setResetResistant_sequence_behaviour(boolean[] sequence, boolean expected, String _description) {
        // The listener is freshly created for each invocation of this test method.
        // No pre‑condition assertions are required because the constructor always
        // initialises {@code resetResistant} to {@code false}.
        // Apply each value in the provided sequence.
        for (boolean value : sequence) {
            listener.setResetResistant(value);
        }
        // Verify that the final state matches the expectation.
        assertEquals(expected, listener.isResetResistant(), "After applying sequence " + java.util.Arrays.toString(sequence));
    }
}