package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyModel_setResource_Test {

    /**
     * Instance under test – created fresh before each test method.
     */
    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN – a clean PropertyModel instance
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the reference to help GC; not strictly required.
        propertyModel = null;
    }

    /**
     * Supplies the data for {@link #setResource_BasicScenarios}.
     */
    private static Stream<Arguments> provideBasicResources() {
        return Stream.of(// typical non‑null resource
        Arguments.of("classpath:config.xml", "classpath:config.xml"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null), // whitespace only
        Arguments.of("   ", "   "), // URL‑like with Unicode character
        Arguments.of("file:/path/to/resource?query=1&val=ß", "file:/path/to/resource?query=1&val=ß"), // control characters (newline + tab)
        Arguments.of("\n\t", "\n\t"));
    }

    @Test
    @DisplayName("setResource should store the provided non‑null string")
    void setResource_ShouldStoreProvidedValue() {
        // GIVEN
        String expectedResource = "classpath:my-config.xml";
        // WHEN
        propertyModel.setResource(expectedResource);
        // THEN
        assertEquals(expectedResource, propertyModel.getResource(), "The resource value returned by getResource() should match the value set via setResource()");
    }

    @Test
    @DisplayName("setResource should allow null values")
    void setResource_ShouldAcceptNull() {
        // GIVEN
        String expectedResource = null;
        // WHEN
        propertyModel.setResource(expectedResource);
        // THEN
        assertNull(propertyModel.getResource(), "The resource field should be null after setting a null value");
    }

    @Test
    @DisplayName("setResource should overwrite a previously set value")
    void setResource_ShouldOverwritePreviousValue() {
        // GIVEN
        propertyModel.setResource("firstResource");
        String newResource = "secondResource";
        // WHEN
        propertyModel.setResource(newResource);
        // THEN
        assertEquals(newResource, propertyModel.getResource(), "The later call to setResource should replace the earlier value");
    }

    /**
     * Verifies that {@code setResource} stores the supplied value and that
     * {@code getResource} returns exactly the same value.
     *
     * The test data includes:
     * <ul>
     *   <li>Typical non‑null string</li>
     *   <li>Empty string</li>
     *   <li>{@code null}</li>
     *   <li>Whitespace‑only string</li>
     *   <li>URL‑like string containing Unicode characters</li>
     *   <li>String with control characters (newline + tab)</li>
     * </ul>
     */
    @ParameterizedTest(name = "setResource(''{0}'') → getResource() = ''{1}''")
    @MethodSource("provideBasicResources")
    void setResource_BasicScenarios(String input, String expected) {
        // WHEN
        propertyModel.setResource(input);
        // THEN
        assertEquals(expected, propertyModel.getResource(), "The resource retrieved should match the value that was set.");
    }

    /**
     * Validates that a very long string (10 000 characters) is stored
     * without truncation.
     */
    @Test
    @DisplayName("setResource should handle a very long string")
    void setResource_VeryLongString() {
        // GIVEN
        // 10,000 'a's
        String longString = "a".repeat(10_000);
        // WHEN
        propertyModel.setResource(longString);
        // THEN
        assertNotNull(propertyModel.getResource(), "Resource should not be null");
        assertEquals(10_000, propertyModel.getResource().length(), "The length of the stored resource should be 10,000");
        assertEquals(longString, propertyModel.getResource(), "The stored resource must be exactly the string that was set");
    }

    /**
     * Checks that a later call to {@code setResource} overwrites the previous value.
     */
    @Test
    @DisplayName("setResource should overwrite a previously set value")
    void setResource_Overwrite() {
        // GIVEN
        propertyModel.setResource("firstResource");
        // WHEN
        propertyModel.setResource("secondResource");
        // THEN
        assertEquals("secondResource", propertyModel.getResource(), "The later call to setResource should replace the earlier value");
    }

    /**
     * Ensures idempotence – setting the same value twice leaves the stored value unchanged.
     */
    @Test
    @DisplayName("setResource should be idempotent for the same value")
    void setResource_Idempotent() {
        // GIVEN
        propertyModel.setResource("same");
        // WHEN
        propertyModel.setResource("same");
        // THEN
        assertEquals("same", propertyModel.getResource(), "Setting the same value twice should leave the resource unchanged");
    }

    /**
     * Verifies that calling {@code setResource} does not affect other independent fields.
     */
    @Test
    @DisplayName("setResource must not modify unrelated properties")
    void setResource_DoesNotAffectOtherFields() {
        // GIVEN – set other fields to known values
        propertyModel.setFile("myFile");
        propertyModel.setValue("myValue");
        propertyModel.setScopeStr("myScope");
        // WHEN – set the resource
        propertyModel.setResource("newResource");
        // THEN – other fields remain as they were
        assertEquals("myFile", propertyModel.getFile(), "The file property should remain unchanged after setResource");
        assertEquals("myValue", propertyModel.getValue(), "The value property should remain unchanged after setResource");
        assertEquals("myScope", propertyModel.getScopeStr(), "The scopeStr property should remain unchanged after setResource");
        assertEquals("newResource", propertyModel.getResource(), "The resource property should be set to the new value");
    }
}
