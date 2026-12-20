package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class PropertyModel_setScopeStr_Test {

    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no leftover references.
        propertyModel = null;
    }

    /**
     * Parameter source for the “setScopeStr functionality” group.
     *
     * <p>Each argument consists of the {@code scopeStr} value to set
     * (may be {@code null}) and a short description used only for readability.</p>
     */
    private static Stream<Arguments> provideFunctionalityCases() {
        return Stream.of(Arguments.of("application", "typical non‑empty string"), Arguments.of("", "empty string"), Arguments.of(null, "null value"));
    }

    /**
     * Parameter source for the “setScopeStr edge cases” group (excluding the
     * overwrite scenario which needs a dedicated test).
     */
    private static Stream<Arguments> provideEdgeCases() {
        String whitespace = "   ";
        String specialChars = "!@#$%^&*()_+-=[]{}|;':\\\",./<>?";
        String unicode = "こんにちは世界";
        String newline = "line1\nline2";
        // 100‑character long string consisting of 'a'
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        return Stream.of(Arguments.of(whitespace, "whitespace‑only string"), Arguments.of(specialChars, "string with many special punctuation characters"), Arguments.of(unicode, "Unicode (non‑ASCII) characters"), Arguments.of(newline, "string containing newline characters"), Arguments.of(longString, "100‑character long string of 'a'"));
    }

    @Test
    @DisplayName("setScopeStr stores the given string and getScopeStr returns it")
    void testSetScopeStr() {
        // given
        String expectedScope = "someScope";
        // when
        propertyModel.setScopeStr(expectedScope);
        // then
        assertEquals(expectedScope, propertyModel.getScopeStr(), "The scope string returned by getScopeStr should match the value set by setScopeStr");
    }

    @Test
    @DisplayName("setScopeStr accepts null values")
    void testSetScopeStrWithNull() {
        // given
        String expectedScope = null;
        // when
        propertyModel.setScopeStr(expectedScope);
        // then
        assertNull(propertyModel.getScopeStr(), "The scope string should be null after setting a null value");
    }

    @Test
    @DisplayName("setScopeStr does not affect other properties")
    void testSetScopeStrDoesNotAffectOtherFields() {
        // given
        propertyModel.setFile("file.txt");
        propertyModel.setResource("resource.xml");
        propertyModel.setValue("someValue");
        String newScope = "newScope";
        // when
        propertyModel.setScopeStr(newScope);
        // then
        assertEquals("file.txt", propertyModel.getFile(), "File property should remain unchanged");
        assertEquals("resource.xml", propertyModel.getResource(), "Resource property should remain unchanged");
        assertEquals("someValue", propertyModel.getValue(), "Value property should remain unchanged");
        assertEquals(newScope, propertyModel.getScopeStr(), "Scope string should be updated");
    }

    @ParameterizedTest(name = "[{index}] setScopeStr with {1}")
    @MethodSource("provideFunctionalityCases")
    void testSetScopeStrFunctionality(String scopeStr, String description) {
        // Arrange: give the model some other data so we can verify they stay untouched.
        propertyModel.setFile("initialFile.txt");
        propertyModel.setResource("initialResource.xml");
        propertyModel.setValue("initialValue");
        // Act
        propertyModel.setScopeStr(scopeStr);
        // Assert: the scope string is stored exactly as supplied.
        assertEquals(scopeStr, propertyModel.getScopeStr(), "Scope string should match the supplied value for case: " + description);
        // Assert: other fields must remain unchanged.
        assertEquals("initialFile.txt", propertyModel.getFile(), "File field must not be altered");
        assertEquals("initialResource.xml", propertyModel.getResource(), "Resource field must not be altered");
        assertEquals("initialValue", propertyModel.getValue(), "Value field must not be altered");
    }

    @ParameterizedTest(name = "[{index}] setScopeStr edge case: {1}")
    @MethodSource("provideEdgeCases")
    void testSetScopeStrEdgeCases(String scopeStr, String description) {
        // Arrange: set other fields to known values.
        propertyModel.setFile("edgeFile.txt");
        propertyModel.setResource("edgeResource.xml");
        propertyModel.setValue("edgeValue");
        // Act
        propertyModel.setScopeStr(scopeStr);
        // Assert: getter returns exactly what was set.
        assertEquals(scopeStr, propertyModel.getScopeStr(), "Scope string should be stored verbatim for case: " + description);
        // Assert: other properties stay untouched.
        assertEquals("edgeFile.txt", propertyModel.getFile(), "File field must remain unchanged");
        assertEquals("edgeResource.xml", propertyModel.getResource(), "Resource field must remain unchanged");
        assertEquals("edgeValue", propertyModel.getValue(), "Value field must remain unchanged");
    }

    /**
     * Specific test for the overwrite behaviour: after a first call with
     * {@code "first"} a subsequent call with {@code "second"} must replace the
     * previously stored value.
     */
    @Test
    @DisplayName("setScopeStr overwrites previous value")
    void testSetScopeStrOverwrite() {
        // Arrange: initialise other fields.
        propertyModel.setFile("overwriteFile.txt");
        propertyModel.setResource("overwriteResource.xml");
        propertyModel.setValue("overwriteValue");
        // First invocation
        propertyModel.setScopeStr("first");
        assertEquals("first", propertyModel.getScopeStr(), "Initial value should be stored correctly");
        // Second invocation – should replace the first one
        propertyModel.setScopeStr("second");
        assertEquals("second", propertyModel.getScopeStr(), "Subsequent call must overwrite the previous scope string");
        // Verify other fields are still intact
        assertEquals("overwriteFile.txt", propertyModel.getFile(), "File field must remain unchanged after overwrite");
        assertEquals("overwriteResource.xml", propertyModel.getResource(), "Resource field must remain unchanged after overwrite");
        assertEquals("overwriteValue", propertyModel.getValue(), "Value field must remain unchanged after overwrite");
    }
}
