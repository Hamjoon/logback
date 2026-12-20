package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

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
        // Clear reference to help GC (optional)
        propertyModel = null;
    }

    private static Stream<Arguments> provideResourceValues() {
        return Stream.of(// Setting a regular non‑null string
        Arguments.of("myResource", "myResource"), // Empty string should be returned unchanged
        Arguments.of("", ""), // Whitespace‑only string should be returned unchanged
        Arguments.of("   ", "   "), // Explicitly setting null should result in null
        Arguments.of(null, null));
    }

    @Test
    @DisplayName("getResource() should return null when no resource is set")
    void getResourceReturnsNullByDefault() {
        // Given: a new PropertyModel with no resource set (setup in @BeforeEach)
        // When
        String actualResource = propertyModel.getResource();
        // Then
        assertNull(actualResource, "Resource should be null when not set");
    }

    @Test
    @DisplayName("getResource() should return the value previously set via setResource")
    void getResourceReturnsValueSetBySetter() {
        // Given
        String expectedResource = "classpath:my-config.xml";
        propertyModel.setResource(expectedResource);
        // When
        String actualResource = propertyModel.getResource();
        // Then
        assertEquals(expectedResource, actualResource, "getResource() should return the same value that was set via setResource()");
    }

    @Test
    @DisplayName("getResource() should reflect the latest value after multiple setResource calls")
    void getResourceReflectsLatestSetValue() {
        // Given
        propertyModel.setResource("first.xml");
        String latestResource = "second.xml";
        propertyModel.setResource(latestResource);
        // When
        String actualResource = propertyModel.getResource();
        // Then
        assertEquals(latestResource, actualResource, "getResource() should return the most recently set resource value");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: setResource({0}) → getResource() == {1}")
    @MethodSource("provideResourceValues")
    @DisplayName("getResource() reflects the value set by setResource()")
    void getResourceReflectsSetValue(String valueToSet, String expectedResult) {
        // Given
        propertyModel.setResource(valueToSet);
        // When
        String actual = propertyModel.getResource();
        // Then
        assertEquals(expectedResult, actual, () -> "Expected getResource() to return [" + expectedResult + "] after setResource(" + valueToSet + ")");
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("getResource() should return the mirrored resource after calling mirror()")
    void getResourceAfterMirroring() {
        // Arrange: create a source model with a known resource
        PropertyModel source = new PropertyModel();
        source.setResource("original");
        // Act: mirror the source into the test instance
        propertyModel.mirror(source);
        // Assert: the test instance now reports the mirrored value
        assertEquals("original", propertyModel.getResource(), "After mirroring, getResource() should return the source's resource");
        // Additionally ensure the source model remains unchanged
        assertEquals("original", source.getResource(), "Source model's resource should stay unchanged after mirroring");
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Setting resource on one PropertyModel must not affect another instance")
    void resourceIsolationBetweenInstances() {
        // Arrange: two independent instances
        PropertyModel first = new PropertyModel();
        PropertyModel second = new PropertyModel();
        // Act: set resource only on the first instance
        first.setResource("unique");
        // Assert: first reports its value, second remains null
        assertEquals("unique", first.getResource(), "First instance should return the value it set");
        assertNull(second.getResource(), "Second instance should remain unaffected and return null");
    }
}