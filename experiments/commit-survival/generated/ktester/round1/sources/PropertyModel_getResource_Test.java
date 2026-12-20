package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyModel_getResource_Test {

    /**
     * Instance under test, created fresh for each test method.
     */
    private PropertyModel propertyModel;

    /**
     * Simple holder for a single test case's input, expected output and description.
     */
    private static class ArgumentsHolder {

        final String input;

        final String expected;

        final String description;

        ArgumentsHolder(String input, String expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            // JUnit5 uses this for the test name when no explicit name is given.
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // PropertyModel has a no‑arg constructor (inherited from NamedModel).
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        propertyModel = null;
    }

    /**
     * Provides a stream of arguments: the value to set via {@code setResource}
     * and the expected value returned by {@code getResource}.
     */
    private static Stream<ArgumentsHolder> singleSetProvider() {
        return Stream.of(// Non‑null normal value
        new ArgumentsHolder("classpath:/my/config.xml", "classpath:/my/config.xml", "After calling setResource(\"classpath:/my/config.xml\"), getResource() must return the exact string that was set."), // Empty string
        new ArgumentsHolder("", "", "When the resource field is set to an empty string, getResource() should return an empty string (not null)."), // Whitespace only
        new ArgumentsHolder("   ", "   ", "If the resource field is set to a string containing only whitespace, getResource() must return that whitespace string unchanged."));
    }

    @Test
    @DisplayName("getResource() returns null when no resource has been set")
    void getResource_returnsNullByDefault() {
        // Given: a freshly constructed PropertyModel (no resource set)
        // When
        String actual = propertyModel.getResource();
        // Then
        assertNull(actual, "Resource should be null before any value is set");
    }

    @Test
    @DisplayName("getResource() returns the value previously set via setResource")
    void getResource_returnsValueSetBySetter() {
        // Given
        String expected = "classpath:my-config.xml";
        propertyModel.setResource(expected);
        // When
        String actual = propertyModel.getResource();
        // Then
        assertEquals(expected, actual, "Getter should return the exact value supplied to the setter");
    }

    @Test
    @DisplayName("setResource does not affect other attributes")
    void setResource_doesNotImpactOtherFields() {
        // Given
        propertyModel.setFile("someFile.xml");
        propertyModel.setName("myProperty");
        propertyModel.setValue("someValue");
        String expectedResource = "classpath:my-config.xml";
        propertyModel.setResource(expectedResource);
        // When
        String actualResource = propertyModel.getResource();
        // Then
        assertAll(() -> assertEquals(expectedResource, actualResource, "Resource getter should return the set value"), () -> assertEquals("someFile.xml", propertyModel.getFile(), "File attribute should remain unchanged"), () -> assertEquals("myProperty", propertyModel.getName(), "Name attribute should remain unchanged"), () -> assertEquals("someValue", propertyModel.getValue(), "Value attribute should remain unchanged"));
    }

    @Test
    @DisplayName("setResource overwrites a previously set value")
    void setResource_overwritesExistingValue() {
        // Given: first value
        String firstValue = "file:/tmp/first.xml";
        propertyModel.setResource(firstValue);
        // When: second value overwrites the first
        String secondValue = "file:/tmp/second.xml";
        propertyModel.setResource(secondValue);
        String actual = propertyModel.getResource();
        // Then
        assertEquals(secondValue, actual, "The second call to setResource should overwrite the first; getResource() must return the latest value");
    }
}