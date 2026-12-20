package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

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
        // Clear reference to help GC (optional)
        propertyModel = null;
    }

    /**
     * Supplies the different input / expected pairs described in the JSON test cases.
     */
    private static Stream<Arguments> provideScopeStrings() {
        // 15 * 1000 = 15000 chars
        String veryLong = "veryLongString".repeat(1000);
        String whitespace = "   ";
        String special = "!@#$%^&*()_+";
        String unicode = "こんにちは世界";
        String newline = "line1\nline2";
        String withNullChar = "abc\u0000def";
        return Stream.of(// normal non‑empty string
        Arguments.of("global", "global"), // empty string
        Arguments.of("", ""), // null (JUnit passes null directly)
        Arguments.of(null, null), // very long string
        Arguments.of(veryLong, veryLong), // whitespace‑only string
        Arguments.of(whitespace, whitespace), // special punctuation characters
        Arguments.of(special, special), // Unicode (Japanese)
        Arguments.of(unicode, unicode), // string containing a newline character
        Arguments.of(newline, newline), // string containing an embedded NUL character
        Arguments.of(withNullChar, withNullChar));
    }

    @Test
    @DisplayName("setScopeStr should store the provided non‑null scope string")
    void setScopeStrStoresProvidedValue() {
        // given
        String expectedScope = "local";
        // when
        propertyModel.setScopeStr(expectedScope);
        // then
        assertEquals(expectedScope, propertyModel.getScopeStr(), "The scope string returned by getScopeStr() should match the value set via setScopeStr()");
    }

    @Test
    @DisplayName("setScopeStr should allow null as a valid value")
    void setScopeStrAcceptsNull() {
        // given
        String expectedScope = null;
        // when
        propertyModel.setScopeStr(expectedScope);
        // then
        assertNull(propertyModel.getScopeStr(), "The scope string should be null after setting a null value");
    }

    @Test
    @DisplayName("setScopeStr should correctly handle empty strings")
    void setScopeStrAcceptsEmptyString() {
        // given
        String expectedScope = "";
        // when
        propertyModel.setScopeStr(expectedScope);
        // then
        assertEquals(expectedScope, propertyModel.getScopeStr(), "The scope string should be an empty string when set to an empty value");
    }

    @ParameterizedTest(name = "[{index}] setScopeStr({0}) → expected: {1}")
    @MethodSource("provideScopeStrings")
    @DisplayName("setScopeStr should store various kinds of strings correctly")
    void setScopeStrVariousInputs(String input, String expected) {
        // when
        propertyModel.setScopeStr(input);
        // then
        assertEquals(expected, propertyModel.getScopeStr(), () -> "Expected getScopeStr() to return the exact value that was set");
    }

    @Test
    @DisplayName("Second call overwrites the first value")
    void setScopeStrSecondCallOverridesFirst() {
        // given
        propertyModel.setScopeStr("first");
        // when
        propertyModel.setScopeStr("second");
        // then
        assertEquals("second", propertyModel.getScopeStr(), "The second call should overwrite the value set by the first call");
    }

    @Test
    @DisplayName("Second call with identical value leaves the stored value unchanged")
    void setScopeStrSecondCallSameValue() {
        // given
        propertyModel.setScopeStr("same");
        // when
        propertyModel.setScopeStr("same");
        // then
        assertEquals("same", propertyModel.getScopeStr(), "Setting the same value again should leave the stored value unchanged");
    }

    @Test
    @DisplayName("Setting scopeStr does not affect other fields (value, file, resource)")
    void setScopeStrDoesNotImpactOtherFields() {
        // arrange – set other fields to distinct non‑null values
        propertyModel.setValue("someValue");
        propertyModel.setFile("someFile.log");
        propertyModel.setResource("someResource.xml");
        // act – now set the scope string
        propertyModel.setScopeStr("onlyScope");
        // assert – scopeStr is set correctly
        assertEquals("onlyScope", propertyModel.getScopeStr(), "Scope string should be set to the provided value");
        // assert – other fields retain their original values
        assertEquals("someValue", propertyModel.getValue(), "Value field must remain unchanged after setting scopeStr");
        assertEquals("someFile.log", propertyModel.getFile(), "File field must remain unchanged after setting scopeStr");
        assertEquals("someResource.xml", propertyModel.getResource(), "Resource field must remain unchanged after setting scopeStr");
    }
}
