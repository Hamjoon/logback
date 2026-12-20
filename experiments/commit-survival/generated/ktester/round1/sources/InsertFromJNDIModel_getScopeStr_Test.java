package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

class InsertFromJNDIModel_getScopeStr_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // The class under test has a no‑arg constructor inherited from Model,
        // so we can instantiate it directly.
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help the garbage collector; not strictly
        // necessary but keeps the pattern consistent with the template.
        model = null;
    }

    @Test
    @DisplayName("getScopeStr() returns null when no value has been set")
    void getScopeStr_ReturnsNull_ByDefault() {
        // Given – a freshly constructed model (setup in @BeforeEach)
        // When
        String result = model.getScopeStr();
        // Then
        assertNull(result, "Expected scopeStr to be null before any setter call");
    }

    @Test
    @DisplayName("getScopeStr() returns the value previously set via setScopeStr")
    void getScopeStr_ReturnsValue_AfterSet() {
        // Given
        String expected = "someScope";
        model.setScopeStr(expected);
        // When
        String actual = model.getScopeStr();
        // Then
        assertEquals(expected, actual, "getScopeStr() should return the exact value supplied to setScopeStr()");
    }

    @Test
    @DisplayName("getScopeStr() correctly returns null after being explicitly set to null")
    void getScopeStr_ReturnsNull_AfterExplicitNullSet() {
        // Given
        model.setScopeStr(null);
        // When
        String result = model.getScopeStr();
        // Then
        assertNull(result, "getScopeStr() should return null after setScopeStr(null) is called");
    }

    @ParameterizedTest(name = "[{index}] setScopeStr(\"{0}\") → getScopeStr() = \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = { "global", "   ", "session" })
    @DisplayName("getScopeStr() returns the exact value that was set via setScopeStr")
    void getScopeStr_ReturnsExactValue_AfterSet(String expected) {
        // Given
        model.setScopeStr(expected);
        // When
        String actual = model.getScopeStr();
        // Then
        assertEquals(expected, actual, "getScopeStr() should return the exact value supplied to setScopeStr()");
    }

    @Test
    @DisplayName("Scope string remains independent of other properties")
    void getScopeStr_IsIndependentFromOtherProperties() {
        // Given – set other properties first
        model.setAs("foo");
        model.setEnvEntryName("bar");
        // Then set the scope string
        String expectedScope = "session";
        model.setScopeStr(expectedScope);
        // When
        String actualScope = model.getScopeStr();
        // Then
        assertEquals(expectedScope, actualScope, "Scope string should be unaffected by values of as or envEntryName");
    }
}
