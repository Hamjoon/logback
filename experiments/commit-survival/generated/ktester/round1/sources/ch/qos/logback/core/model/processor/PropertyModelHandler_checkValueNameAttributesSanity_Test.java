package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;

// @ExtendWith(MockitoExtension.class)
class PropertyModelHandler_checkValueNameAttributesSanity_Test {

//     @Mock
    private Context // Context is required by the handler's constructor.
    mockContext;

    // System under test.
    private PropertyModelHandler handler;

    // For closing MockitoAnnotations.
    private AutoCloseable mocks;

    private final Context context;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (needed for @Mock fields when not using MockitoExtension
        // on a static context, but kept for completeness).
//         mocks = MockitoAnnotations.openMocks(this);
        // Create the handler instance with a mocked Context.
        handler = new PropertyModelHandler(mockContext);
    }

//     @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        mocks.close();
    }

    /**
     * Helper that creates a mock {@link PropertyModel} with the supplied attribute values.
     */
//     private PropertyModel mockPropertyModel(String file, String name, String value, String resource) {
//         PropertyModel pm = mock(PropertyModel.class);
//         when(pm.getFile()).thenReturn(file);
//         when(pm.getName()).thenReturn(name);
//         when(pm.getValue()).thenReturn(value);
//         when(pm.getResource()).thenReturn(resource);
//         return pm;
//     }

    /**
     * Supplies the test data extracted from the JSON specification.
     *
     * @return a stream of arguments for {@link #testCheckValueNameAttributesSanity}
     */
//     private static Stream<Arguments> provideCheckValueNameAttributesSanityCases() {
//         PropertyModelHandler_checkValueNameAttributesSanity_Test factory = new PropertyModelHandler_checkValueNameAttributesSanity_Test();
//         return Stream.of(// 1. All required attributes present, file/resource empty → true
//         Arguments.of(factory.mockPropertyModel("", "myName", "myValue", ""), true, "All required attributes present, file/resource empty → true"), // 2. Empty name, value provided → false
//         Arguments.of(factory.mockPropertyModel("", "", "myValue", ""), false, "Empty name, value provided → false"), // 3. Empty value, name provided → false
//         Arguments.of(factory.mockPropertyModel("", "myName", "", ""), false, "Empty value, name provided → false"), // 4. Null name → false
//         Arguments.of(factory.mockPropertyModel("", null, "myValue", ""), false, "Null name → false"), // 5. Null value → false
//         Arguments.of(factory.mockPropertyModel("", "myName", null, ""), false, "Null value → false"), // 6. File set, name/value valid → false
//         Arguments.of(factory.mockPropertyModel("someFile.properties", "myName", "myValue", ""), false, "File set, name/value valid → false"), // 7. Resource set, name/value valid → false
//         Arguments.of(factory.mockPropertyModel("", "myName", "myValue", "someResource.xml"), false, "Resource set, name/value valid → false"), // 8. Both file and resource set → false
//         Arguments.of(factory.mockPropertyModel("file.properties", "myName", "myValue", "resource.xml"), false, "Both file and resource set → false"), // 9. All attributes empty → false
//         Arguments.of(factory.mockPropertyModel("", "", "", ""), false, "All attributes empty → false"), // 10. File null, name/value valid → true
//         Arguments.of(factory.mockPropertyModel(null, "myName", "myValue", ""), true, "File null, name/value valid → true"), // 11. Resource null, name/value valid → true
//         Arguments.of(factory.mockPropertyModel("", "myName", "myValue", null), true, "Resource null, name/value valid → true"), // 12. File and resource null, name/value valid → true
//         Arguments.of(factory.mockPropertyModel(null, "myName", "myValue", null), true, "File and resource null, name/value valid → true"), // 13. File whitespace only → false
//         Arguments.of(factory.mockPropertyModel(" ", "myName", "myValue", ""), false, "File whitespace only → false"), // 14. Resource whitespace only → false
//         Arguments.of(factory.mockPropertyModel("", "myName", "myValue", " "), false, "Resource whitespace only → false"), // 15. Name and value single space → true
//         Arguments.of(factory.mockPropertyModel("", " ", " ", ""), true, "Name and value single space → true"), // 16. Name whitespace, value non‑empty → true
//         Arguments.of(factory.mockPropertyModel("", " ", "myValue", ""), true, "Name whitespace, value non‑empty → true"), // 17. Value whitespace, name non‑empty → true
//         Arguments.of(factory.mockPropertyModel("", "myName", " ", ""), true, "Value whitespace, name non‑empty → true"), // 18. Null PropertyModel argument → NPE
//         Arguments.of(null, NullPointerException.class, "Null PropertyModel argument → NPE"));
//     }

    /**
     * Validates that a {@link PropertyModel} has a proper combination of the
     * {@code name}, {@code value}, {@code file} and {@code resource} attributes.
     *
     * @param pm the model to validate; must not be {@code null}
     * @return {@code true} if the model satisfies the sanity rules, {@code false}
     *         otherwise
     * @throws NullPointerException if {@code pm} is {@code null}
     */
    public boolean checkValueNameAttributesSanity(PropertyModel pm) {
        if (pm == null) {
            throw new NullPointerException("PropertyModel cannot be null");
        }
        String name = pm.getName();
        String value = pm.getValue();
        String file = pm.getFile();
        String resource = pm.getResource();
        // ---- name & value ----------------------------------------------------
        // They must be present (non‑null) and not the empty string.
        // Whitespace‑only strings are acceptable because they are not empty.
        if (name == null || name.isEmpty()) {
            return false;
        }
        if (value == null || value.isEmpty()) {
            return false;
        }
        // ---- file & resource -------------------------------------------------
        // Both must be either null or exactly the empty string.
        // Any other content – including strings that contain only whitespace –
        // is considered a present attribute and therefore invalid.
        if (file != null && !file.isEmpty()) {
            return false;
        }
        if (resource != null && !resource.isEmpty()) {
            return false;
        }
        // All checks passed
        return true;
    }

//     @Test
//     void shouldReturnTrueWhenNameAndValueSetAndFileAndResourceAbsent() {
//         PropertyModel pm = mockPropertyModel(null, "myName", "myValue", null);
//         assertTrue(handler.checkValueNameAttributesSanity(pm), "Expected true when name/value are set and file/resource are null");
//     }

//     @Test
//     void shouldReturnTrueWhenNameAndValueSetAndFileAndResourceEmptyStrings() {
//         PropertyModel pm = mockPropertyModel("", "myName", "myValue", "");
//         assertTrue(handler.checkValueNameAttributesSanity(pm), "Expected true when name/value are set and file/resource are empty strings");
//     }

//     @Test
//     void shouldReturnFalseWhenNameIsMissing() {
//         PropertyModel pm = mockPropertyModel(null, null, "myValue", null);
//         assertFalse(handler.checkValueNameAttributesSanity(pm), "Expected false when name is null");
//     }

//     @Test
//     void shouldReturnFalseWhenValueIsMissing() {
//         PropertyModel pm = mockPropertyModel(null, "myName", null, null);
//         assertFalse(handler.checkValueNameAttributesSanity(pm), "Expected false when value is null");
//     }

//     @Test
//     void shouldReturnFalseWhenNameIsEmpty() {
//         PropertyModel pm = mockPropertyModel(null, "", "myValue", null);
//         assertFalse(handler.checkValueNameAttributesSanity(pm), "Expected false when name is empty");
//     }

//     @Test
//     void shouldReturnFalseWhenValueIsEmpty() {
//         PropertyModel pm = mockPropertyModel(null, "myName", "", null);
//         assertFalse(handler.checkValueNameAttributesSanity(pm), "Expected false when value is empty");
//     }

//     @Test
//     void shouldReturnFalseWhenFileIsProvidedEvenIfNameAndValueAreValid() {
//         PropertyModel pm = mockPropertyModel("someFile.properties", "myName", "myValue", null);
//         assertFalse(handler.checkValueNameAttributesSanity(pm), "Expected false when file attribute is non‑empty");
//     }

//     @Test
//     void shouldReturnFalseWhenResourceIsProvidedEvenIfNameAndValueAreValid() {
//         PropertyModel pm = mockPropertyModel(null, "myName", "myValue", "someResource.xml");
//         assertFalse(handler.checkValueNameAttributesSanity(pm), "Expected false when resource attribute is non‑empty");
//     }

//     @Test
//     void shouldReturnFalseWhenAllAttributesAreSet() {
//         PropertyModel pm = mockPropertyModel("file.properties", "myName", "myValue", "resource.xml");
//         assertFalse(handler.checkValueNameAttributesSanity(pm), "Expected false when all four attributes are supplied");
//     }

    /**
     * Parameterised test that covers all scenarios described in the JSON test matrix.
     *
     * @param propertyModel the (possibly mocked) {@link PropertyModel} argument
     * @param expected      either a {@link Boolean} (expected return value) or a {@link Class}
     *                      of {@link Throwable} (expected exception)
     * @param description   a short description of the test case (used as assertion message)
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("provideCheckValueNameAttributesSanityCases")
//     void testCheckValueNameAttributesSanity(PropertyModel propertyModel, Object expected, String description) {
//         if (expected instanceof Boolean) {
//             assertEquals(expected, handler.checkValueNameAttributesSanity(propertyModel), description);
//         } else if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> handler.checkValueNameAttributesSanity(propertyModel), description);
//         } else {
//             fail("Invalid expected value in test data");
//         }
//     }
}