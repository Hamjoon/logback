package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getCopyOfPropertyMap_Test {

    @Mock
    Context // mocked Context – no real behavior needed for this test
    mockContext;

    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for each test and populate it with a couple of properties.
        // The constructor that accepts a Context exists in the production code.
        mic = new ModelInterpretationContext(mockContext);
        mic.addSubstitutionProperty("firstKey", "firstValue");
        mic.addSubstitutionProperty("secondKey", "secondValue");
    }

    /**
     * Replaces the internal {@code propertiesMap} with the supplied map (may be {@code null}).
     */
    private void setInternalPropertiesMap(Map<String, String> newMap) {
        try {
            Field f = ModelInterpretationContext.class.getDeclaredField("propertiesMap");
            f.setAccessible(true);
            f.set(mic, newMap);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to set propertiesMap field", e);
        }
    }

    /**
     * Clears the internal {@code propertiesMap} without changing its reference.
     * Useful for the “empty map” test where we want the same instance but no entries.
     */
    private void clearInternalPropertiesMap() {
        Map<String, String> internal = getInternalPropertiesMap();
        if (internal != null) {
            internal.clear();
        }
    }

    @Test
    void getCopyOfPropertyMap_returnsIndependentCopyWithCorrectEntries() {
        // Given – mic already contains two properties (set up in @BeforeEach)
        // When
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        // Then
        assertNotNull(copy, "The returned map should not be null");
        assertEquals(2, copy.size(), "The copy should contain exactly the two entries added");
        assertEquals("firstValue", copy.get("firstKey"));
        assertEquals("secondValue", copy.get("secondKey"));
        // Verify that the returned map is a copy, not the internal map
        copy.put("newKey", "newValue");
        assertFalse(mic.getCopyOfPropertyMap().containsKey("newKey"), "Modifying the returned map must not affect the internal propertiesMap");
    }

    @Test
    void copyConstructor_preservesPropertiesAndProvidesIndependentCopy() {
        // Given – mic already contains two properties (set up in @BeforeEach)
        // When – create a new MIC using the copy‑constructor
        ModelInterpretationContext micCopy = new ModelInterpretationContext(mic);
        // Then – the new instance should have the same properties
        Map<String, String> originalProps = mic.getCopyOfPropertyMap();
        Map<String, String> copiedProps = micCopy.getCopyOfPropertyMap();
        assertEquals(originalProps, copiedProps, "Properties of the copied MIC should be equal to the original");
        // And the two maps must be independent
        copiedProps.put("extraKey", "extraValue");
        assertFalse(mic.getCopyOfPropertyMap().containsKey("extraKey"), "Changing the map from the copied instance must not affect the original instance");
    }

    @Test
    void whenPropertiesMapIsEmpty_returnsNewEmptyIndependentMap() {
        // Arrange: clear the map that was populated in @BeforeEach
        // this clears a copy, not the internal map
        mic.getCopyOfPropertyMap().clear();
        // Use reflection to directly clear the internal map
        clearInternalPropertiesMap();
        // Act
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        // Assert
        assertNotNull(copy, "Returned map must not be null");
        assertTrue(copy.isEmpty(), "Returned map should be empty when internal map is empty");
        // Ensure it is a different instance
        assertNotSame(getInternalPropertiesMap(), copy, "Returned map must be a new instance, not the internal map");
    }

    @Test
    void whenPropertiesMapIsPopulated_returnsCopyWithSameEntries() {
        // Arrange: populate the internal map with several entries
        Map<String, String> internal = getInternalPropertiesMap();
        internal.clear();
        internal.put("host", "localhost");
        internal.put("port", "8080");
        internal.put("mode", "production");
        // Act
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        // Assert
        assertEquals(3, copy.size(), "Copy should contain exactly three entries");
        assertEquals("localhost", copy.get("host"));
        assertEquals("8080", copy.get("port"));
        assertEquals("production", copy.get("mode"));
        // Verify independence
        copy.put("newKey", "newValue");
        assertFalse(mic.getCopyOfPropertyMap().containsKey("newKey"), "Modifying the copy must not affect the internal map");
    }

    @Test
    void whenMapContainsNullKeyAndNullValue_preservesThemInCopy() {
        // Arrange: inject a map containing null key/value via reflection
        Map<String, String> internal = new HashMap<>();
        internal.put(null, null);
        internal.put("regular", "value");
        setInternalPropertiesMap(internal);
        // Act
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        // Assert
        assertEquals(2, copy.size(), "Copy should contain two entries (null key and regular entry)");
        assertTrue(copy.containsKey(null), "Copy must contain the null key");
        assertNull(copy.get(null), "Value for null key must be null");
        assertEquals("value", copy.get("regular"));
    }

    @Test
    void whenInternalPropertiesMapIsNull_throwsNullPointerException() throws Exception {
        // Arrange: force the internal field to null using reflection
        setInternalPropertiesMap(null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> mic.getCopyOfPropertyMap(), "Calling getCopyOfPropertyMap() when internal propertiesMap is null should throw NPE");
    }

    /**
     * Retrieves the internal {@code propertiesMap} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> getInternalPropertiesMap() {
        try {
            Field f = ModelInterpretationContext.class.getDeclaredField("propertiesMap");
            f.setAccessible(true);
            return (Map<String, String>) f.get(mic);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to access propertiesMap field", e);
        }
    }
}
