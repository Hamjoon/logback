package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

// retained from the template; not strictly needed here
@ExtendWith(MockitoExtension.class)
class PropertyModel_setValue_Test {

    /**
     * Instance under test.
     */
    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination.
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference (helps GC in large test suites).
        propertyModel = null;
    }

    /**
     * Supplies a range of strings covering empty, whitespace‑only,
     * special characters, Unicode characters and control characters.
     */
    private static Stream<Arguments> provideStringValues() {
        return Stream.of(// empty string
        Arguments.of(""), // whitespace only
        Arguments.of("   "), // special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':\",./<>?"), // Unicode (Japanese)
        Arguments.of("こんにちは世界"), // newline character
        Arguments.of("line1\nline2"));
    }

    @Test
    @DisplayName("setValue stores the supplied string and getValue returns it")
    void testSetValue_basic() {
        String expected = "sampleValue";
        propertyModel.setValue(expected);
        assertEquals(expected, propertyModel.getValue(), "The value set via setValue should be returned by getValue");
        assertNull(propertyModel.getFile(), "Other fields must stay null");
        assertNull(propertyModel.getResource(), "Other fields must stay null");
        assertNull(propertyModel.getScopeStr(), "Other fields must stay null");
    }

    @Test
    @DisplayName("setValue accepts null and getValue returns null")
    void testSetValue_null() {
        propertyModel.setValue(null);
        assertNull(propertyModel.getValue(), "When null is passed to setValue, getValue should return null");
        assertNull(propertyModel.getFile(), "Other fields must stay null");
        assertNull(propertyModel.getResource(), "Other fields must stay null");
        assertNull(propertyModel.getScopeStr(), "Other fields must stay null");
    }

    @Test
    @DisplayName("setValue does not modify other properties")
    void testSetValue_doesNotAffectOtherFields() {
        // given
        propertyModel.setName("myName");
        propertyModel.setFile("myFile.xml");
        propertyModel.setResource("myResource");
        propertyModel.setScopeStr("context");
        // when
        propertyModel.setValue("newValue");
        // then
        assertEquals("myName", propertyModel.getName());
        assertEquals("myFile.xml", propertyModel.getFile());
        assertEquals("myResource", propertyModel.getResource());
        assertEquals("context", propertyModel.getScopeStr());
        assertEquals("newValue", propertyModel.getValue());
    }

    @ParameterizedTest(name = "setValue with \"{0}\" returns the same value")
    @MethodSource("provideStringValues")
    @DisplayName("setValue stores various edge‑case strings unchanged")
    void testSetValue_variousStrings(String input) {
        propertyModel.setValue(input);
        assertEquals(input, propertyModel.getValue(), "getValue should return exactly the string that was set");
        assertNull(propertyModel.getFile(), "Other fields must stay null");
        assertNull(propertyModel.getResource(), "Other fields must stay null");
        assertNull(propertyModel.getScopeStr(), "Other fields must stay null");
    }

    @Test
    @DisplayName("Repeated calls to setValue overwrite the previous value")
    void testSetValue_repeatedInvocation() {
        propertyModel.setValue("first");
        assertEquals("first", propertyModel.getValue(), "First call should store \"first\"");
        propertyModel.setValue("second");
        assertEquals("second", propertyModel.getValue(), "Second call should overwrite with \"second\"");
    }

    @Test
    @DisplayName("setValue can store a very long string without truncation")
    void testSetValue_longString() {
        // Build a 10 000‑character string (a simple repeat of "a").
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        propertyModel.setValue(longString);
        assertEquals(longString, propertyModel.getValue(), "The long string should be stored and returned unchanged");
        assertNull(propertyModel.getFile(), "Other fields must stay null");
        assertNull(propertyModel.getResource(), "Other fields must stay null");
        assertNull(propertyModel.getScopeStr(), "Other fields must stay null");
    }

    @Test
    @DisplayName("setValue does not modify file, resource or scopeStr after they are set")
    void testSetValue_interactionWithOtherFields() {
        // Initialise other fields first.
        propertyModel.setFile("myFile");
        propertyModel.setResource("myRes");
        propertyModel.setScopeStr("myScope");
        // Now set the value.
        propertyModel.setValue("trimmed");
        // Verify all fields.
        assertEquals("trimmed", propertyModel.getValue(), "Value should be stored correctly");
        assertEquals("myFile", propertyModel.getFile(), "File field must remain unchanged");
        assertEquals("myRes", propertyModel.getResource(), "Resource field must remain unchanged");
        assertEquals("myScope", propertyModel.getScopeStr(), "ScopeStr field must remain unchanged");
    }
}
