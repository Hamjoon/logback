package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_setOutputPatternAsHeader_Test {

    private PatternLayoutEncoderBase<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test before each test.
        encoder = new PatternLayoutEncoderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the GC and isolates tests.
        encoder = null;
    }

    /**
     * Supplies the arguments for {@link #setOutputPatternAsHeader_cases(boolean, Boolean, boolean, String)}.
     *
     * @return a stream of arguments representing each test case
     */
    private static Stream<Arguments> provideSetOutputPatternAsHeaderCases() {
        return Stream.of(// Case 1: call setOutputPatternAsHeader(false) on a fresh encoder – default stays false
        Arguments.of(// no pre‑set true
        false, // value to set
        false, // expected result
        false, "Verify that calling setOutputPatternAsHeader(false) leaves the flag at its default value false."), // Case 2: call setOutputPatternAsHeader(true) on a fresh encoder – flag becomes true
        Arguments.of(// no pre‑set true
        false, // value to set
        true, // expected result
        true, "Set the flag to true and confirm that the getter reflects the new value."), // Case 3: toggle the flag back to false after it has been true
        Arguments.of(// pre‑set true first
        true, // value to set (toggle back)
        false, // expected result
        false, "Toggle the flag back to false after it has been set to true, ensuring the method correctly overwrites the previous state."));
    }

    @Test
    void defaultOutputPatternAsHeader_isFalse() {
        // given – encoder is freshly created in @BeforeEach
        // when – we query the flag without having called the setter
        boolean result = encoder.isOutputPatternAsHeader();
        // then – the default must be false
        assertFalse(result, "outputPatternAsHeader should be false by default");
    }

    @Test
    void setOutputPatternAsHeader_true_setsFlag() {
        // given – encoder is freshly created
        // when
        encoder.setOutputPatternAsHeader(true);
        // then
        assertTrue(encoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be true after setting it to true");
    }

    @Test
    void setOutputPatternAsHeader_false_setsFlag() {
        // given – encoder is freshly created and we first set it to true
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "pre‑condition: flag should be true before resetting to false");
        // when
        encoder.setOutputPatternAsHeader(false);
        // then
        assertFalse(encoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be false after setting it to false");
    }

    /**
     * Parameterized test that covers the three scenarios defined in the JSON test case:
     * <ol>
     *   <li>Setting the flag to {@code false} on a fresh encoder (default unchanged).</li>
     *   <li>Setting the flag to {@code true} on a fresh encoder.</li>
     *   <li>Setting the flag to {@code false} after it has previously been set to {@code true}.</li>
     * </ol>
     *
     * @param preSetTrue   whether the encoder should be pre‑configured with {@code true}
     *                     before the actual call under test (used for the toggle scenario)
     * @param valueToSet   the boolean value passed to {@code setOutputPatternAsHeader}
     * @param expected     the expected result of {@code isOutputPatternAsHeader()} after the call
     * @param description  a human‑readable description for assertion messages
     */
    @ParameterizedTest(name = "{index} => {3}")
    @MethodSource("provideSetOutputPatternAsHeaderCases")
    void setOutputPatternAsHeader_cases(boolean preSetTrue, Boolean valueToSet, boolean expected, String description) {
        // given – optional pre‑condition
        if (preSetTrue) {
            encoder.setOutputPatternAsHeader(true);
            assertTrue(encoder.isOutputPatternAsHeader(), "Pre‑condition failed: flag should be true before toggling to false");
        }
        // when – invoke the method under test
        encoder.setOutputPatternAsHeader(valueToSet);
        // then – verify the getter reflects the expected state
        assertEquals(expected, encoder.isOutputPatternAsHeader(), description);
    }
}
