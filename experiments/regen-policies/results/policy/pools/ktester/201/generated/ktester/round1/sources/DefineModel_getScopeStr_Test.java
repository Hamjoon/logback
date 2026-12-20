package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefineModel_getScopeStr_Test {

    private DefineModel defineModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        defineModel = new DefineModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        defineModel = null;
    }

    static Stream<Arguments> whitespaceProvider() {
        return Stream.of(// spaces, tab, newline
        Arguments.of("   \t\n"), // only tabs
        Arguments.of("\t\t"), // only newlines
        Arguments.of("\n\n"), // mix of other whitespace characters
        Arguments.of(" \r \f "));
    }

    static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("!@#$%^&*()_+[]{}|;':\",./<>?"), Arguments.of("`~\\|<>\"'"), Arguments.of("€£¥•¶§©®™✓"));
    }

    @Test
    @DisplayName("getScopeStr returns null when scopeStr has not been set")
    void testGetScopeStr_DefaultIsNull() {
        // Given: a newly created DefineModel (setup in @BeforeEach)
        // When
        String result = defineModel.getScopeStr();
        // Then
        assertNull(result, "Scope string should be null by default");
    }

    @Test
    @DisplayName("getScopeStr returns the value previously set via setScopeStr")
    void testGetScopeStr_AfterSettingValue() {
        // Given
        String expected = "someScope";
        defineModel.setScopeStr(expected);
        // When
        String actual = defineModel.getScopeStr();
        // Then
        assertEquals(expected, actual, "Getter should return the value set by the setter");
    }

    @Test
    @DisplayName("getScopeStr correctly returns an empty string when set to empty")
    void testGetScopeStr_EmptyString() {
        // Given
        String expected = "";
        defineModel.setScopeStr(expected);
        // When
        String actual = defineModel.getScopeStr();
        // Then
        assertEquals(expected, actual, "Getter should return empty string when that is set");
    }

    @Test
    @DisplayName("getScopeStr returns null after explicitly setting null")
    void testGetScopeStr_SetNull() {
        // Given
        defineModel.setScopeStr(null);
        // When
        String actual = defineModel.getScopeStr();
        // Then
        assertNull(actual, "Getter should return null after setter is called with null");
    }

    @ParameterizedTest(name = "[{index}] whitespace=\"{0}\"")
    @MethodSource("whitespaceProvider")
    @DisplayName("getScopeStr returns the exact whitespace sequence that was set")
    void testGetScopeStr_WhitespaceOnly(String input) {
        // Given
        defineModel.setScopeStr(input);
        // When
        String actual = defineModel.getScopeStr();
        // Then
        assertEquals(input, actual, "Getter must preserve whitespace‑only strings unchanged");
    }

    @ParameterizedTest(name = "[{index}] special=\"{0}\"")
    @MethodSource("specialCharactersProvider")
    @DisplayName("getScopeStr returns strings containing special punctuation and symbols unchanged")
    void testGetScopeStr_SpecialCharacters(String input) {
        // Given
        defineModel.setScopeStr(input);
        // When
        String actual = defineModel.getScopeStr();
        // Then
        assertEquals(input, actual, "Getter must return the exact special‑character string");
    }

    @Test
    @DisplayName("getScopeStr returns a very long string without truncation")
    void testGetScopeStr_LongString() {
        // Build a string of 10,000 'L' characters
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('L');
        }
        String longString = sb.toString();
        // Given
        defineModel.setScopeStr(longString);
        // When
        String actual = defineModel.getScopeStr();
        // Then
        assertEquals(10_000, actual.length(), "Length of returned string should match the set length");
        assertEquals(longString, actual, "Returned long string must be identical to the one set");
    }
}
