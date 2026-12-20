package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_setScopeStr_Test {

    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN – a fresh instance of the class under test
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up reference; not strictly required but keeps the pattern clear
        model = null;
    }

    @Test
    void setScopeStr_assignsValueCorrectly() {
        // GIVEN
        String expectedScope = "application";
        // WHEN
        model.setScopeStr(expectedScope);
        // THEN
        assertEquals(expectedScope, model.getScopeStr(), "The scope string should be stored and returned unchanged.");
    }

    @Test
    void setScopeStr_overwritesPreviousValue() {
        // GIVEN
        String firstValue = "session";
        String secondValue = "request";
        model.setScopeStr(firstValue);
        assertEquals(firstValue, model.getScopeStr(), "Initial value should be set correctly.");
        // WHEN
        model.setScopeStr(secondValue);
        // THEN
        assertEquals(secondValue, model.getScopeStr(), "A subsequent call should overwrite the previous value.");
    }

    @Test
    void setScopeStr_acceptsNull() {
        // GIVEN
        String nullValue = null;
        // WHEN
        model.setScopeStr(nullValue);
        // THEN
        assertNull(model.getScopeStr(), "The method should allow null values without throwing an exception.");
    }

    /**
     * Test normal, empty, and whitespace‑only inputs in a single
     * parameterized test. These correspond to the groups:
     * <ul>
     *   <li>testSetScopeStrNormal</li>
     *   <li>testSetScopeStrEmpty</li>
     *   <li>testSetScopeStrWhitespace</li>
     * </ul>
     */
    @ParameterizedTest(name = "setScopeStr with value \"{0}\"")
    @ValueSource(strings = { // typical JNDI scope (normal case)
    "java:comp/env", // empty string
    "", // three spaces (whitespace only)
    "   " })
    void setScopeStr_variousInputs(String input) {
        // WHEN
        model.setScopeStr(input);
        // THEN
        assertEquals(input, model.getScopeStr(), "Getter should return exactly the value that was set.");
    }

    /**
     * Test handling of a {@code null} argument.
     * Corresponds to the group: testSetScopeStrNull
     */
    @Test
    void setScopeStr_nullArgument() {
        // WHEN
        model.setScopeStr(null);
        // THEN
        assertNull(model.getScopeStr(), "Getter should return null after setting a null value.");
    }

    /**
     * Test that the setter can store and retrieve a very long string.
     * Corresponds to the group: testSetScopeStrLong
     */
    @Test
    void setScopeStr_veryLongString() {
        // Build a long string (over 2 000 characters) – realistic for stress testing
        String longScope = "aVeryLongScopeString_" + "a".repeat(2000);
        // WHEN
        model.setScopeStr(longScope);
        // THEN
        assertEquals(longScope, model.getScopeStr(), "Getter should correctly handle very long scope strings.");
    }
}