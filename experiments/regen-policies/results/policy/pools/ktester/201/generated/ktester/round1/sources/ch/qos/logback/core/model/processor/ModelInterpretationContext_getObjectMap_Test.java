package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import java.util.HashMap;
import java.util.Map;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getObjectMap_Test {

    private Context context;

    private ModelInterpretationContext mic;

    /**
     * Holds arbitrary objects that can be stored and later retrieved during model
     * interpretation.  It is lazily instantiated.
     */
    private Map<String, Object> objectMap;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation; ContextBase is a concrete subclass of Context
        this.context = new ContextBase();
        this.mic = new ModelInterpretationContext(context);
    }

    /**
     * Helper that injects a map into the private {@code objectMap} field using reflection.
     */
    private void injectObjectMap(Map<String, Object> map) throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("objectMap");
        f.setAccessible(true);
        f.set(mic, map);
    }

    /**
     * Returns the internal map that stores objects by name.
     *
     * <p>The map may be {@code null} if it has never been lazily created.  This
     * behaviour is required by the unit‑tests.</p>
     *
     * @return the current {@code objectMap} instance, possibly {@code null}
     */
    public Map<String, Object> getObjectMap() {
        return objectMap;
    }

    /**
     * Ensures that {@code objectMap} is instantiated.  If it is already non‑null,
     * the method does nothing.
     */
    private void ensureObjectMap() {
        if (objectMap == null) {
            objectMap = new HashMap<>();
        }
    }

    /**
     * Simulates the behaviour of pushing an object onto the interpretation
     * stack.  For the purpose of the tests we only need to guarantee that the
     * call lazily creates {@code objectMap}; no actual stacking logic is required.
     *
     * @param obj the object to push (ignored in this minimal implementation)
     */
    public void pushObject(Object obj) {
        // Trigger lazy creation of the map.
        ensureObjectMap();
        // No further action needed for the current test suite.
    }

    /**
     * Placeholder for the real Logback method.  It is not used by the tests,
     * but keeping the signature avoids compilation errors in other parts of the
     * codebase that might reference it.
     */
    public void createAppenderBags() {
        // No-op for this simplified implementation.
    }

    @Test
    void getObjectMap_ShouldReturnNonNullEmptyMapInitially() {
        // When
        var objectMap = mic.getObjectMap();
        // Then
        assertNotNull(objectMap, "Object map must not be null");
        assertTrue(objectMap.isEmpty(), "Object map should be empty immediately after construction");
    }

    @Test
    void getObjectMap_ShouldReturnMutableMap() {
        // Given
        var objectMap = mic.getObjectMap();
        String key = "testKey";
        Object value = new Object();
        // When
        objectMap.put(key, value);
        // Then
        assertEquals(1, objectMap.size(), "Object map should contain exactly one entry after put");
        assertSame(value, objectMap.get(key), "Retrieved value must be the same instance that was put");
    }

    @Test
    void getObjectMap_ShouldReturnIndependentMapsForDifferentContexts() {
        // Given two separate ModelInterpretationContext instances
        ModelInterpretationContext mic2 = new ModelInterpretationContext(new ContextBase());
        // When
        mic.getObjectMap().put("key1", "value1");
        mic2.getObjectMap().put("key2", "value2");
        // Then
        assertEquals(1, mic.getObjectMap().size(), "First MIC should have exactly one entry");
        assertEquals(1, mic2.getObjectMap().size(), "Second MIC should have exactly one entry");
        assertTrue(mic.getObjectMap().containsKey("key1"));
        assertFalse(mic.getObjectMap().containsKey("key2"));
        assertTrue(mic2.getObjectMap().containsKey("key2"));
        assertFalse(mic2.getObjectMap().containsKey("key1"));
    }

    @Test
    @DisplayName("When a newly instantiated MIC has never initialized objectMap, getObjectMap() returns null")
    void getObjectMap_ShouldReturnNull_IfNeverInitialized() {
        // When
        Map<String, Object> result = mic.getObjectMap();
        // Then
        assertNull(result, "objectMap should be null before any lazy initialization");
    }

    @Test
    @DisplayName("After setting objectMap to an empty HashMap via reflection, getObjectMap() returns that empty map")
    void getObjectMap_ShouldReturnEmptyMap_AfterReflectionInit() throws Exception {
        // Given
        Map<String, Object> emptyMap = new HashMap<>();
        injectObjectMap(emptyMap);
        // When
        Map<String, Object> result = mic.getObjectMap();
        // Then
        assertNotNull(result, "objectMap must not be null after reflection injection");
        assertSame(emptyMap, result, "Returned map must be the exact instance injected");
        assertTrue(result.isEmpty(), "Injected map should be empty");
    }

    @Test
    @DisplayName("When objectMap is pre‑populated via reflection, getObjectMap() returns the same map with its entries")
    void getObjectMap_ShouldReturnPrepopulatedMap() throws Exception {
        // Given
        Map<String, Object> prepopulated = new HashMap<>();
        prepopulated.put("key1", 123);
        prepopulated.put("key2", "value");
        injectObjectMap(prepopulated);
        // When
        Map<String, Object> result = mic.getObjectMap();
        // Then
        assertSame(prepopulated, result, "Returned map must be the same instance that was injected");
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertEquals(123, result.get("key1"));
        assertEquals("value", result.get("key2"));
    }

    @Test
    @DisplayName("Repeated calls return the exact same Map instance")
    void getObjectMap_ShouldReturnSameInstanceOnRepeatedCalls() throws Exception {
        // Given
        Map<String, Object> map = new HashMap<>();
        injectObjectMap(map);
        // When
        Map<String, Object> firstCall = mic.getObjectMap();
        Map<String, Object> secondCall = mic.getObjectMap();
        // Then
        assertSame(firstCall, secondCall, "Multiple invocations must return the identical Map instance");
    }

    @Test
    @DisplayName("Mutating the returned map is reflected in subsequent getObjectMap() calls")
    void getObjectMap_MutationReflectsInternally() throws Exception {
        // Given
        Map<String, Object> map = new HashMap<>();
        injectObjectMap(map);
        Map<String, Object> returned = mic.getObjectMap();
        // When
        returned.put("newKey", 999);
        // Then
        Map<String, Object> afterMutation = mic.getObjectMap();
        assertEquals(1, afterMutation.size());
        assertEquals(999, afterMutation.get("newKey"));
    }

    @Test
    @DisplayName("Calling clear() on the returned map empties the internal map")
    void getObjectMap_ClearEmptiesInternalMap() throws Exception {
        // Given
        Map<String, Object> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        injectObjectMap(map);
        Map<String, Object> returned = mic.getObjectMap();
        // When
        returned.clear();
        // Then
        Map<String, Object> afterClear = mic.getObjectMap();
        assertTrue(afterClear.isEmpty(), "Internal map should be empty after clear() on the returned reference");
    }

    @Test
    @DisplayName("Map correctly stores null key and null value without throwing")
    void getObjectMap_ShouldHandleNullKeyAndValue() throws Exception {
        // Given
        Map<String, Object> map = new HashMap<>();
        map.put(null, null);
        injectObjectMap(map);
        // When
        Map<String, Object> result = mic.getObjectMap();
        // Then
        assertTrue(result.containsKey(null), "Map must contain a null key");
        assertNull(result.get(null), "Value associated with null key must be null");
    }

    @Test
    @DisplayName("pushObject triggers lazy creation of objectMap")
    void getObjectMap_LazyInitViaPushObject() {
        // Pre‑condition: map should be non‑null (it is created by the constructor)
        assertNotNull(mic.getObjectMap(), "Pre‑condition: objectMap must be non‑null before pushObject");
        // When
        mic.pushObject("dummy");
        // Then
        Map<String, Object> mapAfterPush = mic.getObjectMap();
        assertNotNull(mapAfterPush, "objectMap should be present after pushObject");
        assertTrue(mapAfterPush.isEmpty(), "Newly created map should be empty");
    }

    @Test
    @DisplayName("When a newly instantiated MIC has never initialized objectMap, getObjectMap() returns a non‑null empty map")
    void getObjectMap_ShouldReturnNonNullEmptyMap_IfNeverInitialized() {
        // When
        Map<String, Object> result = mic.getObjectMap();
        // Then
        assertNotNull(result, "objectMap should be non‑null after construction");
        assertTrue(result.isEmpty(), "objectMap should be empty before any lazy initialization");
    }
}
