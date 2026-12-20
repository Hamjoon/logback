package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppenderRefModel_setRef_Test {

    private AppenderRefModel appenderRefModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        appenderRefModel = new AppenderRefModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        appenderRefModel = null;
    }

    /**
     * Provides simple input/output pairs for setRef.
     * Covers typical, empty, whitespace, special characters,
     * Unicode, control characters and null handling.
     */
    private static Stream<Arguments> simpleRefProvider() {
        return Stream.of(// Typical non‑null value
        Arguments.of("myAppender", "myAppender", "Typical case"), // Empty string
        Arguments.of("", "", "Empty string"), // String with leading/trailing spaces
        Arguments.of("   leading and trailing spaces   ", "   leading and trailing spaces   ", "Whitespace preservation"), // Special symbols
        Arguments.of("!@#$%^&*()_+-=[]{}|;':\",./<>?", "!@#$%^&*()_+-=[]{}|;':\",./<>?", "Special characters"), // Unicode characters and emoji
        Arguments.of("測試🚀", "測試🚀", "Unicode and emoji"), // Control characters (newline and tab)
        Arguments.of("Line1\nLine2\tTabbed", "Line1\nLine2\tTabbed", "Control characters"));
    }

    @Test
    @DisplayName("setRef should store the supplied reference string")
    void setRef_storesProvidedValue() {
        // GIVEN
        String expectedRef = "myAppender";
        // WHEN
        appenderRefModel.setRef(expectedRef);
        // THEN
        assertEquals(expectedRef, appenderRefModel.getRef(), "The ref stored by setRef should be retrievable via getRef");
    }

    @Test
    @DisplayName("setRef should accept null values without throwing")
    void setRef_allowsNull() {
        // GIVEN
        String expectedRef = null;
        // WHEN
        appenderRefModel.setRef(expectedRef);
        // THEN
        assertNull(appenderRefModel.getRef(), "When null is passed to setRef, getRef should return null");
    }

    @Test
    @DisplayName("setRef should overwrite an existing reference")
    void setRef_overwritesPreviousValue() {
        // GIVEN
        appenderRefModel.setRef("firstRef");
        String newRef = "secondRef";
        // WHEN
        appenderRefModel.setRef(newRef);
        // THEN
        assertEquals(newRef, appenderRefModel.getRef(), "Subsequent calls to setRef should replace the previous value");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("simpleRefProvider")
    @DisplayName("setRef stores various simple strings correctly")
    void setRef_storesSimpleStrings(String input, String expected, String description) {
        // WHEN
        appenderRefModel.setRef(input);
        // THEN
        assertEquals(expected, appenderRefModel.getRef(), () -> "setRef should store the exact string for case: " + description);
    }

    @Test
    @DisplayName("setRef should handle null input without throwing")
    void setRef_handlesNullExplicitly() {
        // WHEN
        appenderRefModel.setRef(null);
        // THEN
        assertNull(appenderRefModel.getRef(), "setRef(null) should result in a null ref");
    }

    @Test
    @DisplayName("setRef should store a very long string (stress test)")
    void setRef_storesVeryLongString() {
        // GIVEN: a string of 10,000 'a' characters
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        // WHEN
        appenderRefModel.setRef(longString);
        // THEN
        assertEquals(10_000, appenderRefModel.getRef().length(), "The stored string should have length 10,000");
        assertEquals(longString, appenderRefModel.getRef(), "The stored string should exactly match the input");
    }

    @Test
    @DisplayName("setRef sequential calls should overwrite previous value")
    void setRef_sequentialOverwrite() {
        // GIVEN
        appenderRefModel.setRef("first");
        // WHEN
        appenderRefModel.setRef("second");
        // THEN
        assertEquals("second", appenderRefModel.getRef(), "Second call should overwrite the first value");
    }

    @Test
    @DisplayName("setRef duplicate values should not cause side effects")
    void setRef_duplicateValue() {
        // GIVEN
        appenderRefModel.setRef("duplicate");
        // WHEN
        appenderRefModel.setRef("duplicate");
        // THEN
        assertEquals("duplicate", appenderRefModel.getRef(), "Setting the same value twice should leave the ref unchanged");
    }

    @Test
    @DisplayName("setRef null-to-non‑null transition")
    void setRef_nullToNonNullTransition() {
        // GIVEN
        appenderRefModel.setRef(null);
        // WHEN
        appenderRefModel.setRef("nowNotNull");
        // THEN
        assertEquals("nowNotNull", appenderRefModel.getRef(), "A null ref should be replaceable by a non‑null value");
    }
}