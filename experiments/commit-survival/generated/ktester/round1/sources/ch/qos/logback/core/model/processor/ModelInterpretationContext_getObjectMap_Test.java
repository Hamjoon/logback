import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getObjectMap_Test {

    // Mockito will initialise this mock
    @Mock
//     Context mockContext;

//     ModelInterpretationContext mic;

    class CustomRecordingMap extends HashMap<String, Object> {

        boolean putCalled = false;

        @Override
        public Object put(String key, Object value) {
            putCalled = true;
            return super.put(key, value);
        }
    }

    class LocalCustomRecordingMap extends HashMap<String, Object> {

        boolean putCalled = false;

        @Override
        public Object put(String key, Object value) {
            putCalled = true;
            return super.put(key, value);
        }
    }

    /**
     * Simple {@link HashMap} subclass that records whether {@code put}
     * has been invoked. Used by a few tests to verify that the map
     * returned by the getter is the exact instance stored internally.
     */
    class RecordingMap extends HashMap<String, Object> {

        boolean putCalled = false;

        @Override
        public Object put(String key, Object value) {
            putCalled = true;
            return super.put(key, value);
        }
    }

//     class LocalCustomRecordingMap extends HashMap<String, Object> {

        boolean putCalled = false;

        @Override
        public Object put(String key, Object value) {
            putCalled = true;
            return super.put(key, value);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh ModelInterpretationContext for each test
//         mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Sets the private {@code objectMap} field via reflection.
     *
     * @param map
     * 		the value to assign (may be {@code null})
     */
//     private void setInternalObjectMap(Object map) {
//         try {
//             Field f = ModelInterpretationContext.class.getDeclaredField("objectMap");
//             f.setAccessible(true);
//             f.set(mic, map);
//         } catch (ReflectiveOperationException e) {
//             fail("Failed to set internal objectMap via reflection", e);
//         }
//     }

    /**
     * Retrieves the current value of the private {@code objectMap} field via reflection.
     *
     * @return the raw field value (may be {@code null})
     */
//     private Object getInternalObjectMapRaw() {
//         try {
//             Field f = ModelInterpretationContext.class.getDeclaredField("objectMap");
//             f.setAccessible(true);
//             return f.get(mic);
//         } catch (ReflectiveOperationException e) {
//             fail("Failed to read internal objectMap via reflection", e);
//             // unreachable
//             return null;
//         }
//     }

    @Test
    void getObjectMap_ShouldReturnNonNullAndInitiallyEmptyMap() {
        Map<String, Object> objectMap = mic.getObjectMap();
        assertNotNull(objectMap, "The objectMap returned by getObjectMap() must not be null");
        assertTrue(objectMap.isEmpty(), "The objectMap should be empty immediately after construction");
    }

    @Test
    void getObjectMap_ShouldReturnModifiableMapReference() {
        Map<String, Object> objectMap = mic.getObjectMap();
        // Put a value into the map
        String testKey = "testKey";
        Object testValue = new Object();
        objectMap.put(testKey, testValue);
        // Retrieve the map again and verify the entry is present
        Map<String, Object> retrievedAgain = mic.getObjectMap();
        assertSame(objectMap, retrievedAgain, "getObjectMap() should return the same map instance each time");
        assertEquals(1, retrievedAgain.size(), "Map should contain exactly one entry after insertion");
        assertTrue(retrievedAgain.containsKey(testKey), "Map should contain the inserted key");
        assertSame(testValue, retrievedAgain.get(testKey), "Map should return the exact object that was inserted");
    }

//     @Test
//     void copyConstructor_ShouldCreateIndependentObjectMap() {
//         // Populate the original MIC's objectMap
//         Map<String, Object> originalMap = mic.getObjectMap();
//         originalMap.put("origKey", "origValue");
//         // Create a copy using the copy‑constructor
//         ModelInterpretationContext micCopy = new ModelInterpretationContext(mic);
//         // The copy's objectMap should be a fresh, empty map (the constructor does not copy it)
//         Map<String, Object> copyMap = micCopy.getObjectMap();
//         assertNotNull(copyMap, "Copy's objectMap must not be null");
//         assertTrue(copyMap.isEmpty(), "Copy's objectMap should be empty; it must not share the original map");
//         // Ensure the original map is unchanged by the copy construction
//         assertEquals(1, originalMap.size(), "Original map should still contain the entry added before copying");
//         assertEquals("origValue", originalMap.get("origKey"));
//     }

    @Test
    @DisplayName("When newly constructed, objectMap is null")
    void getObjectMap_NewInstance_ReturnsNull() {
        // No reflection manipulation – the field has never been initialised.
        assertNull(mic.getObjectMap(), "A freshly created ModelInterpretationContext should return null from getObjectMap()");
    }

    @Test
    @DisplayName("After reflection‑setting to empty HashMap, same instance is returned")
    void getObjectMap_EmptyHashMap_ReturnsExactInstance() {
        Map<String, Object> empty = new HashMap<>();
        setInternalObjectMap(empty);
        Map<String, Object> returned = mic.getObjectMap();
        assertSame(empty, returned, "getObjectMap() must return the exact map instance set via reflection");
        assertTrue(returned.isEmpty(), "The returned map should be empty");
    }

    @Test
    @DisplayName("Map populated via reflection is visible through getter")
    void getObjectMap_PopulatedViaReflection_ContainsEntry() {
        Map<String, Object> map = new HashMap<>();
        map.put("key", "value");
        setInternalObjectMap(map);
        Map<String, Object> returned = mic.getObjectMap();
        assertEquals(1, returned.size(), "Returned map should contain exactly one entry");
        assertEquals("value", returned.get("key"), "Returned map must contain the key/value pair that was inserted via reflection");
    }

    @Test
    @DisplayName("Returned map is live – modifications affect internal state")
    void getObjectMap_ModifyReturnedMap_ReflectsInternally() {
        Map<String, Object> map = new HashMap<>();
        setInternalObjectMap(map);
        Map<String, Object> returned = mic.getObjectMap();
        returned.put("newKey", 12345);
        // Verify the internal field now holds the new entry
        Object raw = getInternalObjectMapRaw();
        assertTrue(raw instanceof Map, "Internal field should still be a Map");
        @SuppressWarnings("unchecked")
        Map<String, Object> internal = (Map<String, Object>) raw;
        assertEquals(12345, internal.get("newKey"), "Modification of the returned map must be reflected inside the context");
    }

    @Test
    @DisplayName("Resetting the field to null makes getter return null again")
    void getObjectMap_ResetToNull_ReturnsNull() {
        // initialise
        setInternalObjectMap(new HashMap<>());
        assertNotNull(mic.getObjectMap(), "Map should be non‑null after initialisation");
        // reset
        setInternalObjectMap(null);
        assertNull(mic.getObjectMap(), "After resetting the internal field to null, getObjectMap() must return null");
    }

    @Test
    @DisplayName("Repeated calls return the same map instance")
    void getObjectMap_RepeatedCalls_ReturnSameInstance() {
        Map<String, Object> map = new HashMap<>();
        setInternalObjectMap(map);
        Map<String, Object> first = mic.getObjectMap();
        Map<String, Object> second = mic.getObjectMap();
        Map<String, Object> third = mic.getObjectMap();
        assertSame(first, second, "Second call should return the same instance as the first");
        assertSame(first, third, "Third call should also return the same instance");
    }

    @Test
    @DisplayName("Unmodifiable map is returned unchanged and throws on put")
    void getObjectMap_UnmodifiableMap_Behaviour() {
        Map<String, Object> modifiable = new HashMap<>();
        Map<String, Object> unmodifiable = Collections.unmodifiableMap(modifiable);
        setInternalObjectMap(unmodifiable);
        Map<String, Object> returned = mic.getObjectMap();
        assertSame(unmodifiable, returned, "Getter must return the exact unmodifiable map instance");
        assertThrows(UnsupportedOperationException.class, () -> returned.put("k", "v"), "Attempting to modify the unmodifiable map should throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("Clearing the returned map clears the internal state")
    void getObjectMap_ClearMap_ReflectsInternally() {
        Map<String, Object> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        setInternalObjectMap(map);
        Map<String, Object> returned = mic.getObjectMap();
        returned.clear();
        assertTrue(mic.getObjectMap().isEmpty(), "After clearing the returned map, the internal map must be empty");
    }

    @Test
    @DisplayName("Custom Map implementation is returned unchanged and its behaviour is preserved")
    void getObjectMap_CustomMapImplementation_BehaviourPreserved() {
        class LocalCustomRecordingMap extends HashMap<String, Object> {

            boolean putCalled = false;

            @Override
            public Object put(String key, Object value) {
                putCalled = true;
                return super.put(key, value);
            }
        }
        LocalCustomRecordingMap customMap = new LocalCustomRecordingMap();
        setInternalObjectMap(customMap);
        Map<String, Object> returned = mic.getObjectMap();
        assertSame(customMap, returned, "Getter must return the custom map instance");
        // Trigger the custom behaviour
        returned.put("x", "y");
        assertTrue(customMap.putCalled, "Custom map's put method should have been invoked");
        assertEquals("y", customMap.get("x"));
    }

    @Test
    @DisplayName("Corrupt internal state (non‑Map) causes ClassCastException")
    void getObjectMap_CorruptField_ThrowsClassCastException() {
        setInternalObjectMap("I am not a map");
        assertThrows(ClassCastException.class, () -> mic.getObjectMap(), "When the internal field holds an incompatible type, getObjectMap() should throw ClassCastException");
    }
}