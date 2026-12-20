package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyModelHandler_checkValueNameAttributesSanity_Test {

    @Mock
    private Context // Context is required by the handler's constructor.
    mockContext;

    // System under test.
    private PropertyModelHandler handler;

    // For closing MockitoAnnotations.
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (needed for @Mock fields when not using MockitoExtension
        // on a static context, but kept for completeness).
        mocks = MockitoAnnotations.openMocks(this);
        // Create the handler instance with a mocked Context.
        handler = new PropertyModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        mocks.close();
    }

    /**
     * Helper that creates a mock {@link PropertyModel} with the supplied attribute values.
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
     *
     * @return a stream of arguments for {@link #testCheckValueNameAttributesSanity}
     */
    private static Stream<Arguments> provideCheckValueNameAttributesSanityCases() {
        PropertyModelHandler_checkValueNameAttributesSanity_Test factory = new PropertyModelHandler_checkValueNameAttributesSanity_Test();
        return Stream.of(// 1. All required attributes are present (non‑empty name/value) and optional attributes are empty.
        Arguments.of(factory.mockPropertyModel("", "myName", "myValue", ""), true, "All required attributes present, file/resource empty → true"), // 2. Name is empty while value is provided.
        Arguments.of(factory.mockPropertyModel("", "", "myValue", ""), false, "Empty name, value provided → false"), // 3. Value is empty while name is provided.
        Arguments.of(factory.mockPropertyModel("", "myName", "", ""), false, "Empty value, name provided → false"), // 4. Name is null.
        Arguments.of(factory.mockPropertyModel("", null, "myValue", ""), false, "Null name → false"), // 5. Value is null.
        Arguments.of(factory.mockPropertyModel("", "myName", null, ""), false, "Null value → false"), // 6. File attribute is set while name/value are valid.
        Arguments.of(factory.mockPropertyModel("someFile.properties", "myName", "myValue", ""), false, "File set, name/value valid → false"), // 7. Resource attribute is set while name/value are valid.
        Arguments.of(factory.mockPropertyModel("", "myName", "myValue", "someResource.xml"), false, "Resource set, name/value valid → false"), // 8. Both file and resource are set.
        Arguments.of(factory.mockPropertyModel("file.properties", "myName", "myValue", "resource.xml"), false, "Both file and resource set → false"), // 9. All attributes are empty.
        Arguments.of(factory.mockPropertyModel("", "", "", ""), false, "All attributes empty → false"), // 10. File attribute is null (treated as empty).
        Arguments.of(factory.mockPropertyModel(null, "myName", "myValue", ""), true, "File null, name/value valid → true"), // 11. Resource attribute is null (treated as empty).
        Arguments.of(factory.mockPropertyModel("", "myName", "myValue", null), true, "Resource null, name/value valid → true"), // 12. Both file and resource are null.
        Arguments.of(factory.mockPropertyModel(null, "myName", "myValue", null), true, "File and resource null, name/value valid → true"), // 13. File contains only whitespace (not considered empty by OptionHelper).
        Arguments.of(factory.mockPropertyModel(" ", "myName", "myValue", ""), false, "File whitespace only → false"), // 14. Resource contains only whitespace.
        Arguments.of(factory.mockPropertyModel("", "myName", "myValue", " "), false, "Resource whitespace only → false"), // 15. Name and value consist of a single space character (non‑empty).
        Arguments.of(factory.mockPropertyModel("", " ", " ", ""), true, "Name and value single space → true"), // 16. Name is a whitespace string, value non‑empty.
        Arguments.of(factory.mockPropertyModel("", " ", "myValue", ""), true, "Name whitespace, value non‑empty → true"), // 17. Value is a whitespace string, name non‑empty.
        Arguments.of(factory.mockPropertyModel("", "myName", " ", ""), true, "Value whitespace, name non‑empty → true"), // 18. Passing a null PropertyModel should throw NullPointerException.
        Arguments.of(null, NullPointerException.class, "Null PropertyModel argument → NPE"));
    }

    @Test
    void shouldReturnTrueWhenNameAndValueSetAndFileAndResourceAbsent() {
        PropertyModel pm = mockPropertyModel(null, "myName", "myValue", null);
        assertTrue(handler.checkValueNameAttributesSanity(pm), "Expected true when name/value are set and file/resource are null");
    }

    @Test
    void shouldReturnTrueWhenNameAndValueSetAndFileAndResourceEmptyStrings() {
        PropertyModel pm = mockPropertyModel("", "myName", "myValue", "");
        assertTrue(handler.checkValueNameAttributesSanity(pm), "Expected true when name/value are set and file/resource are empty strings");
    }

    @Test
    void shouldReturnFalseWhenNameIsMissing() {
        PropertyModel pm = mockPropertyModel(null, null, "myValue", null);
        assertFalse(handler.checkValueNameAttributesSanity(pm), "Expected false when name is null");
    }

    @Test
    void shouldReturnFalseWhenValueIsMissing() {
        PropertyModel pm = mockPropertyModel(null, "myName", null, null);
        assertFalse(handler.checkValueNameAttributesSanity(pm), "Expected false when value is null");
    }

    @Test
    void shouldReturnFalseWhenNameIsEmpty() {
        PropertyModel pm = mockPropertyModel(null, "", "myValue", null);
        assertFalse(handler.checkValueNameAttributesSanity(pm), "Expected false when name is empty");
    }

    @Test
    void shouldReturnFalseWhenValueIsEmpty() {
        PropertyModel pm = mockPropertyModel(null, "myName", "", null);
        assertFalse(handler.checkValueNameAttributesSanity(pm), "Expected false when value is empty");
    }

    @Test
    void shouldReturnFalseWhenFileIsProvidedEvenIfNameAndValueAreValid() {
        PropertyModel pm = mockPropertyModel("someFile.properties", "myName", "myValue", null);
        assertFalse(handler.checkValueNameAttributesSanity(pm), "Expected false when file attribute is non‑empty");
    }

    @Test
    void shouldReturnFalseWhenResourceIsProvidedEvenIfNameAndValueAreValid() {
        PropertyModel pm = mockPropertyModel(null, "myName", "myValue", "someResource.xml");
        assertFalse(handler.checkValueNameAttributesSanity(pm), "Expected false when resource attribute is non‑empty");
    }

    @Test
    void shouldReturnFalseWhenAllAttributesAreSet() {
        PropertyModel pm = mockPropertyModel("file.properties", "myName", "myValue", "resource.xml");
        assertFalse(handler.checkValueNameAttributesSanity(pm), "Expected false when all four attributes are supplied");
    }

    /**
     * Parameterised test that covers all scenarios described in the JSON test matrix.
     *
     * @param propertyModel the (possibly mocked) {@link PropertyModel} argument
     * @param expected      either a {@link Boolean} (expected return value) or a {@link Class}
     *                      of {@link Throwable} (expected exception)
     * @param description   a short description of the test case (used as assertion message)
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideCheckValueNameAttributesSanityCases")
    void testCheckValueNameAttributesSanity(PropertyModel propertyModel, Object expected, String description) {
        if (expected instanceof Boolean) {
            assertEquals(expected, handler.checkValueNameAttributesSanity(propertyModel), description);
        } else if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> handler.checkValueNameAttributesSanity(propertyModel), description);
        } else {
            fail("Invalid expected value in test data");
        }
    }
}
