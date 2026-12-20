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
class PropertyModel_getResource_Test {

    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        propertyModel = null;
    }

    private static Stream<Arguments> basicResourceProvider() {
        return Stream.of(// expected value, description
        Arguments.of(null, "Default value – should be null when never set"), Arguments.of("exampleResource", "After setResource(\"exampleResource\")"), Arguments.of("", "Empty string should be returned unchanged"), Arguments.of("   ", "Whitespace‑only string should be returned unchanged"), // Reset to null after a non‑null value
        Arguments.of(null, "After setResource(null) following a non‑null value"));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("\n\t\r"), Arguments.of("path/with/slash\\back"), Arguments.of("unicode-✓-✕"));
    }

    @Test
    void getResource_ShouldReturnNull_WhenResourceNotSet() {
        // Given: a newly created PropertyModel (resource not set)
        // When
        String actual = propertyModel.getResource();
        // Then
        assertNull(actual, "Resource should be null when it has not been set");
    }

    @Test
    void getResource_ShouldReturnValue_WhenResourceIsSet() {
        // Given
        String expectedResource = "classpath:/my/config.properties";
        propertyModel.setResource(expectedResource);
        // When
        String actualResource = propertyModel.getResource();
        // Then
        assertEquals(expectedResource, actualResource, "getResource() should return the value that was set via setResource()");
    }

    @ParameterizedTest(name = "{index} => expected=''{0}'' ({1})")
    @MethodSource("basicResourceProvider")
    void getResource_BasicScenarios(String expected, String description) {
        // Given
        propertyModel.setResource(expected);
        // When
        String actual = propertyModel.getResource();
        // Then
        assertEquals(expected, actual, description);
    }

    @Test
    void getResource_ResetToNull_AfterNonNull() {
        // Set a non‑null value first
        propertyModel.setResource("temp");
        // Reset to null
        propertyModel.setResource(null);
        // Verify
        assertNull(propertyModel.getResource(), "Calling setResource(null) should reset the field to null");
    }

    @Test
    void getResource_MultipleUpdates_SecondWins() {
        propertyModel.setResource("first");
        propertyModel.setResource("second");
        assertEquals("second", propertyModel.getResource(), "The most recent setResource value should be returned");
    }

    @Test
    void getResource_MultipleUpdates_ResetToNull() {
        propertyModel.setResource("alpha");
        propertyModel.setResource(null);
        assertNull(propertyModel.getResource(), "After resetting with setResource(null) the getter must return null");
    }

    @Test
    void getResource_MultipleUpdates_NullFirstThenValue() {
        // no effect, still null
        propertyModel.setResource(null);
        propertyModel.setResource("beta");
        assertEquals("beta", propertyModel.getResource(), "Setting a value after a null reset should store the new value");
    }

    @ParameterizedTest(name = "{index} => expected=''{0}''")
    @MethodSource("specialCharactersProvider")
    void getResource_SpecialCharacters(String expected) {
        propertyModel.setResource(expected);
        assertEquals(expected, propertyModel.getResource(), "Resource containing special characters must be preserved exactly");
    }

    @Test
    void getResource_LargeString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        propertyModel.setResource(longString);
        assertEquals(longString, propertyModel.getResource(), "A long string (100 chars) should be returned unchanged");
    }

    @Test
    void getResource_AfterOtherSetters_NoSideEffect() {
        propertyModel.setFile("someFile");
        propertyModel.setScopeStr("local");
        propertyModel.setValue("val");
        propertyModel.setResource("res");
        assertEquals("res", propertyModel.getResource(), "Other fields must not affect the resource value");
    }

    @Test
    void getResource_IdempotentSet() {
        propertyModel.setResource("same");
        // second call with identical value
        propertyModel.setResource("same");
        assertEquals("same", propertyModel.getResource(), "Repeatedly setting the same value must leave the getter unchanged");
    }

    @Test
    void getResource_LeadingTrailingWhitespace() {
        String expected = "  abc  ";
        propertyModel.setResource(expected);
        assertEquals(expected, propertyModel.getResource(), "Whitespace at the start and end of the string must be preserved");
    }
}