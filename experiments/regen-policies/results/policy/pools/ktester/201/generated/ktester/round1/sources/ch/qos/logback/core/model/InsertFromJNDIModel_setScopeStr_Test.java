package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class InsertFromJNDIModel_setScopeStr_Test {

    /**
     * Instance under test, created fresh for each test method.
     */
    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new model instance before each test to guarantee isolation.
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC and makes the intent clear.
        model = null;
    }

    static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of("global", "global"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null), // whitespace only
        Arguments.of("   ", "   "));
    }

    static Stream<Arguments> edgeCaseProvider() {
        String greek = "αβγδεζηθικλμνξοπρστυφχψω";
        String special = "!@#$%^&*()_+-=[]{}|;':\",.<>/?`~";
        String whitespace = "   leading and trailing spaces   ";
        String newlines = "line1\nline2\r\nline3";
        // 1000 'x' characters
        String longString = "x".repeat(1000);
        return Stream.of(Arguments.of("a", "a"), Arguments.of(greek, greek), Arguments.of(newlines, newlines), Arguments.of(special, special), Arguments.of(whitespace, whitespace), Arguments.of(longString, longString));
    }

    static Stream<Arguments> interactionProvider() {
        return Stream.of(// set other fields first, then scopeStr
        Arguments.of("application", "myAs", "myEnv", "application", "myAs", "myEnv"), // set scopeStr first, then other fields
        Arguments.of("request", "newAs", "newEnv", "request", "newAs", "newEnv"));
    }

    @Test
    @DisplayName("setScopeStr should store the provided string and be retrievable via getScopeStr")
    void testSetScopeStr() {
        // given
        String expectedScope = "application";
        // when
        model.setScopeStr(expectedScope);
        // then
        assertEquals(expectedScope, model.getScopeStr(), "The value returned by getScopeStr() should match the value passed to setScopeStr()");
    }

    @Test
    @DisplayName("setScopeStr should accept null values")
    void testSetScopeStrWithNull() {
        // given
        String expectedScope = null;
        // when
        model.setScopeStr(expectedScope);
        // then
        assertNull(model.getScopeStr(), "When null is passed to setScopeStr(), getScopeStr() should return null");
    }

    @Test
    @DisplayName("setScopeStr should overwrite a previously set value")
    void testSetScopeStrOverwrite() {
        // given
        String firstValue = "session";
        String secondValue = "request";
        model.setScopeStr(firstValue);
        assertEquals(firstValue, model.getScopeStr(), "Initial setScopeStr should store the first value");
        // when
        model.setScopeStr(secondValue);
        // then
        assertEquals(secondValue, model.getScopeStr(), "Subsequent call to setScopeStr should replace the previous value");
    }

    @ParameterizedTest(name = "[{index}] setScopeStr(\"{0}\") → getScopeStr() = \"{1}\"")
    @MethodSource("basicFunctionalityProvider")
    @DisplayName("setScopeStr basic functionality")
    void testSetScopeStrBasic(String input, String expected) {
        // when
        model.setScopeStr(input);
        // then
        assertEquals(expected, model.getScopeStr(), "The getter should return exactly the value passed to the setter");
    }

    @Test
    @DisplayName("setScopeStr does not affect other fields")
    void testSetScopeStrDoesNotAffectOtherFields() {
        // pre‑condition: other fields are null by default
        assertNull(model.getAs(), "Initial as should be null");
        assertNull(model.getEnvEntryName(), "Initial envEntryName should be null");
        // when
        model.setScopeStr("session");
        // then
        assertEquals("session", model.getScopeStr(), "scopeStr should be set correctly");
        assertNull(model.getAs(), "as must remain null after setting scopeStr");
        assertNull(model.getEnvEntryName(), "envEntryName must remain null after setting scopeStr");
    }

    @ParameterizedTest(name = "[{index}] setScopeStr(\"{0}\") → getScopeStr() = \"{1}\"")
    @MethodSource("edgeCaseProvider")
    @DisplayName("setScopeStr edge cases")
    void testSetScopeStrEdgeCases(String input, String expected) {
        model.setScopeStr(input);
        assertEquals(expected, model.getScopeStr(), "Edge case value should be stored unchanged");
    }

    @Test
    @DisplayName("setScopeStr repeated calls – overwrite previous value")
    void testSetScopeStrRepeatedCallsOverwrite() {
        model.setScopeStr("first");
        assertEquals("first", model.getScopeStr(), "First value should be stored");
        model.setScopeStr("second");
        assertEquals("second", model.getScopeStr(), "Second call should overwrite the first value");
    }

    @Test
    @DisplayName("setScopeStr repeated calls – null followed by non‑null")
    void testSetScopeStrRepeatedCallsNullThenNonNull() {
        model.setScopeStr(null);
        assertNull(model.getScopeStr(), "After setting null, getter should return null");
        model.setScopeStr("nonNull");
        assertEquals("nonNull", model.getScopeStr(), "Non‑null value after null should replace the null");
    }

    @ParameterizedTest(name = "[{index}] setAs({2}), setEnvEntryName({3}), setScopeStr({0})")
    @MethodSource("interactionProvider")
    @DisplayName("setScopeStr interaction with other setters")
    void testInteractionWithOtherSetters(String scopeInput, String asInput, String envEntryInput, String expectedScope, String expectedAs, String expectedEnv) {
        // Set other fields first if they are non‑null
        if (asInput != null) {
            model.setAs(asInput);
        }
        if (envEntryInput != null) {
            model.setEnvEntryName(envEntryInput);
        }
        // Set scopeStr
        model.setScopeStr(scopeInput);
        // Verify all three fields
        assertEquals(expectedScope, model.getScopeStr(), "scopeStr should retain the value supplied to setScopeStr");
        assertEquals(expectedAs, model.getAs(), "as field should retain its previously set value");
        assertEquals(expectedEnv, model.getEnvEntryName(), "envEntryName field should retain its previously set value");
    }

    @Test
    @DisplayName("Changing as or envEntryName after setScopeStr does not modify scopeStr")
    void testSettersAfterScopeStrDoNotAffectScopeStr() {
        model.setScopeStr("initial");
        assertEquals("initial", model.getScopeStr());
        model.setAs("changedAs");
        model.setEnvEntryName("changedEnv");
        assertEquals("initial", model.getScopeStr(), "Scope string must stay unchanged after modifying other fields");
        assertEquals("changedAs", model.getAs());
        assertEquals("changedEnv", model.getEnvEntryName());
    }
}
