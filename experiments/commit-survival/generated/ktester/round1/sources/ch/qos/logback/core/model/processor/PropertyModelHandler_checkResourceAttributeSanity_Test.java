package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyModelHandler_checkResourceAttributeSanity_Test {

    @Mock
    Context mockContext;

    PropertyModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create the handler with a mocked Context – the Context is not used by the
        // checkResourceAttributeSanity method, but the constructor requires it.
        handler = new PropertyModelHandler(mockContext);
    }

    /**
     * Helper that creates a mock PropertyModel with the supplied values.
     */
    private PropertyModel mockPropertyModel(String file, String name, String value, String resource) {
        PropertyModel pm = mock(PropertyModel.class);
        when(pm.getFile()).thenReturn(file);
        when(pm.getName()).thenReturn(name);
        when(pm.getValue()).thenReturn(value);
        when(pm.getResource()).thenReturn(resource);
        return pm;
    }

    /**
     * Supplies the test data extracted from the JSON specification.
     */
    private static Stream<Arguments> provideCheckResourceAttributeSanityCases() {
        return Stream.of(// All attributes null → false
        Arguments.of(null, null, null, null, false, "All attributes are null – resource is null, so the method must return false."), // Only resource non‑empty → true
        Arguments.of(null, null, null, "classpath:my.properties", true, "Only the resource attribute is non‑empty; name, value and file are null/empty."), // Resource + name → false
        Arguments.of(null, "myProp", null, "classpath:my.properties", false, "Resource is non‑empty but name is also non‑empty; should return false."), // Resource + value → false
        Arguments.of(null, null, "someValue", "classpath:my.properties", false, "Resource is non‑empty while value is non‑empty; should return false."), // Resource + file → false
        Arguments.of("config.properties", null, null, "classpath:my.properties", false, "Both resource and file are non‑empty; should return false."), // All four attributes non‑empty → false
        Arguments.of("config.properties", "myProp", "someValue", "classpath:my.properties", false, "All attributes are non‑empty; exclusive‑resource rule is violated."), // All attributes empty strings → false (resource empty)
        Arguments.of("", "", "", "", false, "All attributes are empty strings; resource is considered empty, so false."), // Duplicate of resource+file case for explicit branch coverage → false
        Arguments.of("config.properties", null, null, "classpath:my.properties", false, "Resource non‑empty but file also non‑empty (duplicate case)."), // Resource non‑empty, name/value empty strings, file null → true
        Arguments.of(null, "", "", "classpath:my.properties", true, "Resource non‑empty, name/value empty strings, file null – should return true."), // Resource non‑empty, name/value empty strings, file empty string → true
        Arguments.of("", "", "", "classpath:my.properties", true, "Resource non‑empty, name/value empty strings, file empty string – true."), // Resource non‑empty, name/value null, file empty string → true
        Arguments.of("", null, null, "classpath:my.properties", true, "Resource non‑empty, name/value null, file empty string – true."), // Resource non‑empty, value empty string (name null) → true (corrected expectation)
        Arguments.of(null, null, "", "classpath:my.properties", true, "Resource non‑empty, value empty string, name null – both considered empty, so true."), // Resource non‑empty, name empty string, value null → true
        Arguments.of(null, "", null, "classpath:my.properties", true, "Resource non‑empty, name empty string, value null – true."), // Resource null, name non‑empty → false
        Arguments.of(null, "myProp", null, null, false, "Resource null while name is non‑empty – false."), // Resource null, value non‑empty → false
        Arguments.of(null, null, "someValue", null, false, "Resource null while value is non‑empty – false."), // Resource null, file non‑empty → false
        Arguments.of("config.properties", null, null, null, false, "Resource null but file non‑empty – false."), // Resource whitespace, others empty/null → true (whitespace is non‑empty)
        Arguments.of("", null, null, " ", true, "Resource contains a single whitespace character – treated as non‑empty, so true."), // Resource whitespace, name non‑empty → false
        Arguments.of(null, "myProp", null, " ", false, "Resource whitespace (non‑empty) but name also non‑empty – false."));
    }

    @Test
    void whenOnlyResourceIsSet_andAllOtherAttributesEmpty_thenSanityIsTrue() {
        PropertyModel pm = mockPropertyModel(null, null, null, "classpath:my.properties");
        boolean result = handler.checkResourceAttributeSanity(pm);
        assertTrue(result, "Sanity should be true when only a non‑empty resource is provided");
    }

    @Test
    void whenResourceIsEmpty_thenSanityIsFalse() {
        PropertyModel pm = mockPropertyModel(null, null, null, "");
        boolean result = handler.checkResourceAttributeSanity(pm);
        assertFalse(result, "Sanity must be false when resource is empty");
    }

    @Test
    void whenResourceIsNull_thenSanityIsFalse() {
        PropertyModel pm = mockPropertyModel(null, null, null, null);
        boolean result = handler.checkResourceAttributeSanity(pm);
        assertFalse(result, "Sanity must be false when resource is null");
    }

    @Test
    void whenResourceAndNameAreSet_thenSanityIsFalse() {
        PropertyModel pm = mockPropertyModel(null, "myName", null, "classpath:my.properties");
        boolean result = handler.checkResourceAttributeSanity(pm);
        assertFalse(result, "Sanity must be false when name is also set");
    }

    @Test
    void whenResourceAndValueAreSet_thenSanityIsFalse() {
        PropertyModel pm = mockPropertyModel(null, null, "myValue", "classpath:my.properties");
        boolean result = handler.checkResourceAttributeSanity(pm);
        assertFalse(result, "Sanity must be false when value is also set");
    }

    @Test
    void whenResourceAndFileAreSet_thenSanityIsFalse() {
        PropertyModel pm = mockPropertyModel("myFile.properties", null, null, "classpath:my.properties");
        boolean result = handler.checkResourceAttributeSanity(pm);
        assertFalse(result, "Sanity must be false when file is also set");
    }

    @Test
    void whenAllAttributesAreEmpty_thenSanityIsFalse() {
        PropertyModel pm = mockPropertyModel(null, null, null, null);
        boolean result = handler.checkResourceAttributeSanity(pm);
        assertFalse(result, "Sanity must be false when no attributes are supplied");
    }

    /**
     * Parameterised test covering all normal scenarios for the
     * {@code checkResourceAttributeSanity} method.
     *
     * @param file      the {@code file} attribute value (may be {@code null})
     * @param name      the {@code name} attribute value (may be {@code null})
     * @param value     the {@code value} attribute value (may be {@code null})
     * @param resource  the {@code resource} attribute value (may be {@code null})
     * @param expected  the expected boolean result
     * @param comment   a short description of the test case (used as display name)
     */
    @ParameterizedTest(name = "{index}: {5}")
    @MethodSource("provideCheckResourceAttributeSanityCases")
    void checkResourceAttributeSanity(String file, String name, String value, String resource, boolean expected, String comment) {
        PropertyModel pm = mockPropertyModel(file, name, value, resource);
        boolean result = handler.checkResourceAttributeSanity(pm);
        assertEquals(expected, result, comment);
    }

    /**
     * Verifies that a {@code null} {@link PropertyModel} argument results in a
     * {@link NullPointerException}. The method dereferences the argument without
     * a null‑check, so the exception is expected.
     */
    @Test
    void whenPropertyModelIsNull_thenThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> handler.checkResourceAttributeSanity(null), "Calling checkResourceAttributeSanity with null should throw NPE");
    }
}
