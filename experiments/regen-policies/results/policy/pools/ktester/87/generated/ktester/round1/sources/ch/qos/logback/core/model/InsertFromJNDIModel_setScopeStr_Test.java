package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class InsertFromJNDIModel_setScopeStr_Test {

    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the pattern consistent.
        model = null;
    }

    /**
     * Supplies the arguments for {@link #testSetScopeStr(String, String)}.
     *
     * <p>Each {@link Arguments} entry corresponds to one test case from the
     * supplied JSON.  The values are expressed as real Java literals, e.g.
     * {@code "a".repeat(1000)} for the long‑string case.
     */
    private static Stream<Arguments> provideScopeStrCases() {
        return Stream.of(// Typical non‑empty string
        Arguments.of("application", "application"), // Empty string
        Arguments.of("", ""), // Null argument
        Arguments.of(null, null), // Whitespace only
        Arguments.of("   ", "   "), // Very long string (1000 'a' characters)
        Arguments.of("a".repeat(1000), "a".repeat(1000)), // Unicode characters (é, 汉, ☃)
        Arguments.of("\u00E9\u6C49\u2603", "\u00E9\u6C49\u2603"), // String containing a variety of special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':,.<>/?", "!@#$%^&*()_+-=[]{}|;':,.<>/?"));
    }

    @Test
    @DisplayName("setScopeStr should store the provided non‑null string")
    void testSetScopeStrStoresValue() {
        // given
        String expected = "application";
        // when
        model.setScopeStr(expected);
        // then
        assertEquals(expected, model.getScopeStr(), "The scopeStr field should contain the value passed to setScopeStr");
    }

    @Test
    @DisplayName("setScopeStr should accept null values")
    void testSetScopeStrAcceptsNull() {
        // given
        String expected = null;
        // when
        model.setScopeStr(expected);
        // then
        assertNull(model.getScopeStr(), "The scopeStr field should be null after setting a null value");
    }

    @ParameterizedTest(name = "[{index}] setScopeStr({0}) → expected {1}")
    @MethodSource("provideScopeStrCases")
    @DisplayName("setScopeStr stores the provided value (including null) correctly")
    void testSetScopeStr(String input, String expected) {
        // when
        model.setScopeStr(input);
        // then
        assertEquals(expected, model.getScopeStr(), () -> "After setScopeStr(\"" + input + "\") the getter should return \"" + expected + "\"");
    }

    @Test
    @DisplayName("setScopeStr called twice should keep the latest value")
    void testSetScopeStrOverwrite() {
        // first call
        model.setScopeStr("initial");
        // second call with a different value
        model.setScopeStr("updated");
        // the getter must return the value from the second call
        assertEquals("updated", model.getScopeStr(), "The second invocation of setScopeStr should overwrite the previous value");
    }
}
