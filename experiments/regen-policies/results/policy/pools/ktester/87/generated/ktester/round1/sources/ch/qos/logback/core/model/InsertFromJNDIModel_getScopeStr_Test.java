package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class InsertFromJNDIModel_getScopeStr_Test {

    /**
     * Instance of the class under test, created before each test method.
     */
    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // The class under test has a public no‑arg constructor inherited from Model.
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        model = null;
    }

    @Test
    @DisplayName("getScopeStr() returns null when no value has been set")
    void getScopeStr_ReturnsNull_ByDefault() {
        // Given: a freshly instantiated model (set up in @BeforeEach)
        // When
        String result = model.getScopeStr();
        // Then
        assertNull(result, "Expected getScopeStr() to return null when not initialized");
    }

    @Test
    @DisplayName("getScopeStr() returns the value previously set via setScopeStr(String)")
    void getScopeStr_ReturnsValue_AfterSet() {
        // Given
        String expected = "myScope";
        model.setScopeStr(expected);
        // When
        String actual = model.getScopeStr();
        // Then
        assertEquals(expected, actual, "getScopeStr() should return the exact value that was set with setScopeStr()");
    }

    @Test
    @DisplayName("getScopeStr() correctly handles empty string")
    void getScopeStr_ReturnsEmptyString_WhenSetToEmpty() {
        // Given
        String expected = "";
        model.setScopeStr(expected);
        // When
        String actual = model.getScopeStr();
        // Then
        assertEquals(expected, actual, "getScopeStr() should return an empty string when that is what was set");
    }

    @Test
    @DisplayName("getScopeStr() correctly handles whitespace-only strings")
    void getScopeStr_ReturnsWhitespaceString_WhenSetToWhitespace() {
        // Given
        String expected = "   ";
        model.setScopeStr(expected);
        // When
        String actual = model.getScopeStr();
        // Then
        assertEquals(expected, actual, "getScopeStr() should preserve whitespace-only values");
    }

    @Test
    @DisplayName("Special characters – string containing various punctuation")
    void getScopeStr_ReturnsSpecialCharactersString() {
        // Given
        String expected = "scope_!@#$%^&*()_+=-[]{}|;:',.<>/?";
        model.setScopeStr(expected);
        // When
        String actual = model.getScopeStr();
        // Then
        assertEquals(expected, actual, "getScopeStr() must return the exact special‑character string without alteration");
    }

    @Test
    @DisplayName("Long string – very long scope string is returned unchanged")
    void getScopeStr_ReturnsLongString_Unmodified() {
        // Given
        String expected = "aVeryLongScopeStringThatExceedsTypicalLengths.................................................................";
        model.setScopeStr(expected);
        // When
        String actual = model.getScopeStr();
        // Then
        assertEquals(expected, actual, "Even for a very long string, getScopeStr() must return the full content unchanged");
    }

    @Test
    @DisplayName("Instance independence – two models keep separate scope strings")
    void getScopeStr_InstancesAreIndependent() {
        // Given two distinct instances
        InsertFromJNDIModel first = new InsertFromJNDIModel();
        InsertFromJNDIModel second = new InsertFromJNDIModel();
        first.setScopeStr("firstScope");
        second.setScopeStr("secondScope");
        // When
        String firstResult = first.getScopeStr();
        String secondResult = second.getScopeStr();
        // Then
        assertEquals("firstScope", firstResult, "First instance should retain its own scope string");
        assertEquals("secondScope", secondResult, "Second instance should retain its own scope string");
    }

    @Test
    @DisplayName("Null handling – setScopeStr(null) stores null")
    void getScopeStr_ReturnsNull_AfterExplicitNullSet() {
        // Given
        model.setScopeStr(null);
        // When
        String result = model.getScopeStr();
        // Then
        assertNull(result, "Calling setScopeStr(null) should result in getScopeStr() returning null");
    }

    @Test
    @DisplayName("Unicode characters – Chinese characters and emojis are preserved")
    void getScopeStr_ReturnsUnicodeString_Unchanged() {
        // Given
        String expected = "测试🌟🚀";
        model.setScopeStr(expected);
        // When
        String actual = model.getScopeStr();
        // Then
        assertEquals(expected, actual, "Unicode characters (Chinese and emojis) must be preserved exactly when retrieved");
    }

    @Test
    @DisplayName("Multiple updates – later set overwrites earlier value")
    void getScopeStr_ReturnsMostRecentValue_AfterMultipleSets() {
        // Given
        model.setScopeStr("firstValue");
        // overwrite
        model.setScopeStr("secondValue");
        // When
        String actual = model.getScopeStr();
        // Then
        assertEquals("secondValue", actual, "The last call to setScopeStr should determine the value returned by getScopeStr");
    }

    @Test
    @DisplayName("Interaction with other setters – setting 'as' does not affect scope")
    void getScopeStr_UnaffectedByOtherSetters() {
        // Given
        model.setScopeStr("myScope");
        // unrelated field
        model.setAs("myAlias");
        // When
        String actual = model.getScopeStr();
        // Then
        assertEquals("myScope", actual, "Setting other fields (e.g., 'as') must not affect the stored scope string");
    }
}
