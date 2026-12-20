package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ParamModel_getValue_Test {

    private ParamModel paramModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        paramModel = new ParamModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the pattern consistent.
        paramModel = null;
    }

    /**
     * Supplies the different input / expected pairs for the parameterized test.
     *
     * <p>Each {@code Arguments} instance contains a single {@link String} that represents the
     * expected result of {@code getValue()}. A {@code null} entry represents the
     * “no value set” scenario.
     *
     * @return a stream of arguments for the test
     */
    private static Stream<Arguments> valueProvider() {
        return Stream.of(// 1. default state – no call to setValue()
        Arguments.of((String) null), // 2. regular non‑empty string
        Arguments.of("testValue"), // 3. empty string – should be preserved
        Arguments.of(""), // 4. Unicode / special characters
        Arguments.of("Spécial_ß∂ƒ©"), // 5. leading/trailing whitespace
        Arguments.of("   leading and trailing spaces   "));
    }

    @Test
    @DisplayName("getValue() returns the value that was set via setValue()")
    void testGetValueReturnsSetValue() {
        // given
        String expected = "someValue";
        paramModel.setValue(expected);
        // when
        String actual = paramModel.getValue();
        // then
        assertEquals(expected, actual, "getValue() should return the value that was set");
    }

    @Test
    @DisplayName("getValue() returns null when no value has been set")
    void testGetValueReturnsNullWhenUnset() {
        // given
        // No call to setValue – the field is still its default null.
        // when
        String actual = paramModel.getValue();
        // then
        assertNull(actual, "getValue() should return null when the value has not been set");
    }

    /**
     * Parameterized test that verifies {@link ParamModel#getValue()} returns the exact value
     * that was previously supplied via {@link ParamModel#setValue(String)}.
     *
     * <p>If the expected value is {@code null}, we deliberately do **not** call {@code setValue},
     * mimicking the “no value set” situation.
     *
     * @param expected the value that we expect {@code getValue()} to return (may be {@code null})
     */
    @ParameterizedTest(name = "case {index}: expected=\"{0}\"")
    @MethodSource("valueProvider")
    @DisplayName("ParamModel.getValue() returns the value set via setValue() or null when unset")
    void testGetValueVarious(String expected) {
        // given – only set the value when we have a non‑null expectation
        if (expected != null) {
            paramModel.setValue(expected);
        }
        // when
        String actual = paramModel.getValue();
        // then
        assertEquals(expected, actual, () -> "getValue() should return the value that was set (or null if never set)");
    }
}