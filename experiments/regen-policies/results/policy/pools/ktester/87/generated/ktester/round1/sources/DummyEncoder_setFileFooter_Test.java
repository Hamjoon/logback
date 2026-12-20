package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_setFileFooter_Test {

    // Instance under test
    private DummyEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor (the default state is fine for testing setFileFooter)
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required but keeps the pattern consistent
        encoder = null;
    }

    /**
     * Supplies the arguments for {@link #setFileFooter_variousScenarios(String, String, String)}.
     *
     * <p>Each {@code Arguments} instance corresponds to one test case from the JSON input.
     * The third element is the expected result of {@code getFileFooter()}.</p>
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideSetFileFooterCases() {
        return Stream.of(// Assign a regular non‑empty string
        Arguments.of("END", null, "END"), // Assign an empty string (should return empty, not null)
        Arguments.of("", null, ""), // Assign null (no guarding against null)
        Arguments.of(null, null, null), // Call setFileFooter twice; second value overwrites the first
        Arguments.of("first", "second", "second"), // Assign a string containing a line separator; stored unchanged
        Arguments.of("Line1\nLine2", null, "Line1\nLine2"));
    }

    @Test
    void setFileFooter_assignsProvidedValue() {
        // given
        String expectedFooter = "myFooter";
        // when
        encoder.setFileFooter(expectedFooter);
        // then
        assertEquals(expectedFooter, encoder.getFileFooter(), "The fileFooter should be stored and returned by getFileFooter()");
    }

    @Test
    void setFileFooter_allowsNullValue() {
        // given
        String expectedFooter = null;
        // when
        encoder.setFileFooter(expectedFooter);
        // then
        assertNull(encoder.getFileFooter(), "Setting a null fileFooter should be reflected by getFileFooter()");
    }

    @Test
    void setFileFooter_overwritesPreviousValue() {
        // given
        String firstFooter = "first";
        String secondFooter = "second";
        encoder.setFileFooter(firstFooter);
        assertEquals(firstFooter, encoder.getFileFooter(), "Pre‑condition: first value should be stored");
        // when
        encoder.setFileFooter(secondFooter);
        // then
        assertEquals(secondFooter, encoder.getFileFooter(), "Subsequent calls should overwrite the previous fileFooter value");
    }

    /**
     * Parameterized test that covers all {@code setFileFooter} scenarios.
     *
     * <ul>
     *   <li>Assign a regular non‑empty string.</li>
     *   <li>Assign an empty string.</li>
     *   <li>Assign {@code null}.</li>
     *   <li>Call {@code setFileFooter} twice – the second call must overwrite the first.</li>
     *   <li>Assign a string containing a line separator.</li>
     * </ul>
     *
     * @param firstValue   the first value passed to {@code setFileFooter}; may be {@code null}
     * @param secondValue  optional second call value; may be {@code null} to indicate “no second call”
     * @param expected     the value that {@code getFileFooter()} is expected to return after the calls
     */
    @ParameterizedTest(name = "[{index}] first=\"{0}\", second=\"{1}\" → expected=\"{2}\"")
    @MethodSource("provideSetFileFooterCases")
    void setFileFooter_variousScenarios(String firstValue, String secondValue, String expected) {
        // First (or only) invocation
        encoder.setFileFooter(firstValue);
        // Optional second invocation – only performed when a distinct second value is supplied
        if (secondValue != null) {
            encoder.setFileFooter(secondValue);
        }
        // Verify the final state matches the expectation
        assertEquals(expected, encoder.getFileFooter(), "After setFileFooter calls the getter should return the expected value");
    }
}
