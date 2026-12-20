package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyModel_setScopeStr_Test {

    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        propertyModel = null;
    }

    /**
     * Supplies all argument tuples for {@link #testSetScopeStrVarious(...)}.
     */
    private static Stream<Arguments> provideSetScopeStrCases() {
        // 2000 'a' characters
        String longString = "a".repeat(2000);
        return Stream.of(// typical non‑null, non‑empty scope
        Arguments.of("global", null, "global", null, null, null, false, "Assign a typical non‑null, non‑empty scope string"), // empty string
        Arguments.of("", null, "", null, null, null, false, "Assign an empty string to ensure no special handling"), // null value
        Arguments.of(null, null, null, null, null, null, false, "Assign null to verify the setter accepts null"), // another typical value
        Arguments.of("session", null, "session", null, null, null, false, "Confirm that setting scopeStr does not affect other fields"), // leading/trailing whitespace
        Arguments.of("  scoped  ", null, "  scoped  ", null, null, null, false, "Assign a string with leading/trailing whitespace"), // extremely long string
        Arguments.of(longString, null, longString, null, null, null, false, "Assign an extremely long scope string (2000 'a's)"), // special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':,./<>?", null, "!@#$%^&*()_+-=[]{}|;':,./<>?", null, null, null, false, "Assign a string containing various special characters"), // Unicode characters and emoji
        Arguments.of("unicode-测试-🚀", null, "unicode-测试-🚀", null, null, null, false, "Assign a Unicode string with non‑ASCII characters and emoji"), // double‑set scenario: first then second
        Arguments.of("first", "second", "second", null, null, null, true, "Set scopeStr twice; later value should overwrite earlier one"), // pre‑populated other fields should stay unchanged
        Arguments.of("override", null, "override", "someValue", "someFile", "someResource", false, "Pre‑populate value, file, resource then set scopeStr"));
    }

    /**
     * Helper that asserts {@code value}, {@code file} and {@code resource}
     * are still {@code null} (the default state) – used by the additional
     * simple cases where no pre‑population is performed.
     */
    private void assertAllUnchanged() {
        assertNull(propertyModel.getValue(), "Value should remain null");
        assertNull(propertyModel.getFile(), "File should remain null");
        assertNull(propertyModel.getResource(), "Resource should remain null");
    }

    @Test
    @DisplayName("setScopeStr should store the provided scope string")
    void testSetScopeStr() {
        // given
        String expectedScope = "context";
        // when
        propertyModel.setScopeStr(expectedScope);
        // then
        assertEquals(expectedScope, propertyModel.getScopeStr(), "The scope string returned by getScopeStr() should match the value set via setScopeStr()");
    }

    @Test
    @DisplayName("setScopeStr should accept null values")
    void testSetScopeStrWithNull() {
        // given
        String expectedScope = null;
        // when
        propertyModel.setScopeStr(expectedScope);
        // then
        assertNull(propertyModel.getScopeStr(), "The scope string should be null after setting a null value");
    }

    /**
     * Parameterized test that covers typical, empty, {@code null},
     * whitespace, long, special‑character and Unicode inputs as well as
     * the double‑set scenario.
     *
     * <p>Each argument tuple contains:
     * <ul>
     *   <li>firstScope – the value passed to the first {@code setScopeStr}</li>
     *   <li>secondScope – the value passed to a second call (or {@code null})</li>
     *   <li>expectedScope – the value that {@code getScopeStr()} must return</li>
     *   <li>preValue – a value to pre‑populate {@code value} (or {@code null})</li>
     *   <li>preFile – a value to pre‑populate {@code file} (or {@code null})</li>
     *   <li>preResource – a value to pre‑populate {@code resource} (or {@code null})</li>
     *   <li>doubleSet – {@code true} if the test should invoke the setter twice</li>
     *   <li>description – a human readable description used as the test name</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "{index}: {7}")
    @MethodSource("provideSetScopeStrCases")
    void testSetScopeStrVarious(String firstScope, String secondScope, String expectedScope, String preValue, String preFile, String preResource, boolean doubleSet, String description) {
        // Pre‑populate other fields when required
        if (preValue != null) {
            propertyModel.setValue(preValue);
        }
        if (preFile != null) {
            propertyModel.setFile(preFile);
        }
        if (preResource != null) {
            propertyModel.setResource(preResource);
        }
        // Apply the setter (once or twice depending on the case)
        if (doubleSet) {
            propertyModel.setScopeStr(firstScope);
            propertyModel.setScopeStr(secondScope);
        } else {
            propertyModel.setScopeStr(firstScope);
        }
        // Verify the stored scope string
        assertEquals(expectedScope, propertyModel.getScopeStr(), "Scope string should match the expected value after setScopeStr");
        // Verify that other properties remain untouched
        assertEquals(preValue, propertyModel.getValue(), "Value property must remain unchanged");
        assertEquals(preFile, propertyModel.getFile(), "File property must remain unchanged");
        assertEquals(preResource, propertyModel.getResource(), "Resource property must remain unchanged");
    }

    /**
     * Additional explicit tests that mirror the JSON group
     * {@code setScopeStr_additionalCases}. They are kept separate for
     * readability, but they reuse the same verification logic.
     */
    @Test
    @DisplayName("Assign a string that contains leading and trailing whitespace")
    void testSetScopeStrWhitespace() {
        String expected = "  scoped  ";
        propertyModel.setScopeStr(expected);
        assertEquals(expected, propertyModel.getScopeStr(), "Whitespace should be preserved exactly");
        assertAllUnchanged();
    }

    @Test
    @DisplayName("Assign an extremely long scope string (2000 'a' characters)")
    void testSetScopeStrVeryLong() {
        String expected = "a".repeat(2000);
        propertyModel.setScopeStr(expected);
        assertEquals(expected, propertyModel.getScopeStr(), "The long string must be stored without truncation");
        assertAllUnchanged();
    }

    @Test
    @DisplayName("Assign a string containing various special characters")
    void testSetScopeStrSpecialChars() {
        String expected = "!@#$%^&*()_+-=[]{}|;':,./<>?";
        propertyModel.setScopeStr(expected);
        assertEquals(expected, propertyModel.getScopeStr(), "Special characters must be stored verbatim");
        assertAllUnchanged();
    }

    @Test
    @DisplayName("Assign a Unicode string (including non‑ASCII characters and emoji)")
    void testSetScopeStrUnicode() {
        String expected = "unicode-测试-🚀";
        propertyModel.setScopeStr(expected);
        assertEquals(expected, propertyModel.getScopeStr(), "Unicode characters must be stored correctly");
        assertAllUnchanged();
    }
}