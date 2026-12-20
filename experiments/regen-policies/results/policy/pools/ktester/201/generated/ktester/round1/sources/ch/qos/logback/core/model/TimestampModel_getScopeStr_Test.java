package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TimestampModel_getScopeStr_Test {

    private TimestampModel timestampModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify the reference (optional, helps GC in large suites).
        timestampModel = null;
    }

    /**
     * Supplies a stream of arguments for {@link #getScopeStr_ReturnsExactValueSetBySetter}.
     *
     * The cases correspond to the JSON test cases:
     * <ul>
     *   <li>global string</li>
     *   <li>empty string</li>
     *   <li>whitespace‑only string</li>
     * </ul>
     */
    private static Stream<Arguments> provideScopeStrings() {
        return Stream.of(Arguments.of("global", "global"), Arguments.of("", ""), Arguments.of("   ", "   "));
    }

    @Test
    @DisplayName("getScopeStr() should return null when no value has been set")
    void getScopeStr_ReturnsNullByDefault() {
        // Given: a newly created TimestampModel (set up in @BeforeEach)
        // When
        String actual = timestampModel.getScopeStr();
        // Then
        assertNull(actual, "Expected scopeStr to be null before any setter call");
    }

    @Test
    @DisplayName("getScopeStr() should return the value previously set via setScopeStr")
    void getScopeStr_ReturnsValueSetBySetter() {
        // Given
        String expectedScope = "myScopeValue";
        timestampModel.setScopeStr(expectedScope);
        // When
        String actual = timestampModel.getScopeStr();
        // Then
        assertEquals(expectedScope, actual, "getScopeStr() should return the exact value that was set by setScopeStr()");
    }

    @Test
    @DisplayName("getScopeStr() should reflect subsequent changes to scopeStr")
    void getScopeStr_ReflectsSubsequentChanges() {
        // Given first value
        String firstValue = "firstScope";
        timestampModel.setScopeStr(firstValue);
        assertEquals(firstValue, timestampModel.getScopeStr(), "Initial set value should be returned");
        // When changing to a second value
        String secondValue = "secondScope";
        timestampModel.setScopeStr(secondValue);
        // Then
        assertEquals(secondValue, timestampModel.getScopeStr(), "Getter should return the most recently set value");
    }

    /**
     * Parameterized test that checks the getter after setting various
     * legitimate values (including empty and whitespace‑only strings).
     *
     * @param input    the string passed to {@code setScopeStr}
     * @param expected the expected result from {@code getScopeStr}
     */
    @ParameterizedTest(name = "setScopeStr({0}) → getScopeStr() == {1}")
    @MethodSource("provideScopeStrings")
    @DisplayName("getScopeStr() should return the exact value set by setScopeStr")
    void getScopeStr_ReturnsExactValueSetBySetter(String input, String expected) {
        // Given
        timestampModel.setScopeStr(input);
        // When
        String actual = timestampModel.getScopeStr();
        // Then
        assertEquals(expected, actual, () -> "Getter should return the exact value that was set (input: " + input + ")");
    }

    @Test
    @DisplayName("setScopeStr(null) should overwrite previous value with null")
    void getScopeStr_NullOverridesPreviousValue() {
        // Given a non‑null initial value
        timestampModel.setScopeStr("initial");
        assertEquals("initial", timestampModel.getScopeStr(), "Pre‑condition: getter must return the initially set value");
        // When setting null
        timestampModel.setScopeStr(null);
        // Then the getter should return null
        assertNull(timestampModel.getScopeStr(), "After setScopeStr(null) the getter must return null");
    }
}