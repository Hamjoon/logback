package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getObjectMap_Test {

    private Context mockContext;

    private ModelInterpretationContext mic;

    /**
     * A map that can be used by model processors to store arbitrary objects.
     */
    private Map<String, Object> objectMap;

    /**
     * The Logback context associated with this interpretation context.
     */
    private final Context context;

//     @BeforeEach
    void setupBeforeEach() {
        // A simple mock of Context is sufficient – the constructor only stores the reference.
        mockContext = org.mockito.Mockito.mock(Context.class);
        mic = new ModelInterpretationContext(mockContext);
    }

    /* --------------------------------------------------------------
     * Helper to set the private `objectMap` field via reflection.
     * -------------------------------------------------------------- */
//     private void setObjectMap(ModelInterpretationContext target, Map<String, Object> map) {
//         try {
//             Field f = ModelInterpretationContext.class.getDeclaredField("objectMap");
//             f.setAccessible(true);
//             f.set(target, map);
//         } catch (ReflectiveOperationException e) {
//             fail("Unable to set objectMap via reflection: " + e.getMessage());
//         }
//     }

    /**
     * Returns the current {@code objectMap}.  The method does **not**
     * initialise the map; it may return {@code null} if the map has not
     * been set (e.g., immediately after construction).  Tests manipulate
     * the field directly via reflection when they need a concrete map.
     *
     * @return the map held by this context, possibly {@code null}.
     */
    public Map<String, Object> getObjectMap() {
        return objectMap;
    }

    /**
     * Ensures that {@code objectMap} is non‑null by creating a new empty
     * {@code HashMap} if necessary, and returns the map.  This method is
     * handy for production code but is not required by the unit tests.
     *
     * @return a non‑null map instance.
     */
    public Map<String, Object> ensureObjectMap() {
        if (objectMap == null) {
            objectMap = new HashMap<>();
        }
        return objectMap;
    }

    /**
     * Placeholder for the original {@code createAppenderBags} method.
     * The real implementation is not needed for the current test suite,
     * but the method is kept to preserve API compatibility.
     */
    public void createAppenderBags() {
        // No‑op – kept for API compatibility.
    }

    /**
     * Returns the associated Logback {@link Context}.
     *
     * @return the context
     */
    public Context getContext() {
        return context;
    }

//     @Test
//     void getObjectMap_returnsNonNullAndInitiallyEmpty() {
//         Map<String, Object> map = mic.getObjectMap();
//         assertNotNull(map, "The object map should never be null after construction");
//         assertTrue(map.isEmpty(), "The object map should be empty immediately after construction");
//     }

//     @Test
//     void getObjectMap_returnsSameInstanceAndIsModifiable() {
//         Map<String, Object> firstAccess = mic.getObjectMap();
//         assertNotNull(firstAccess);
//         // Modify the map via the reference returned
//         String key = "myKey";
//         Object value = new Object();
//         firstAccess.put(key, value);
//         // Subsequent calls must return the same map instance containing the entry
//         Map<String, Object> secondAccess = mic.getObjectMap();
//         assertSame(firstAccess, secondAccess, "Subsequent calls must return the same map instance");
//         assertEquals(1, secondAccess.size(), "Map should contain exactly one entry after insertion");
//         assertTrue(secondAccess.containsKey(key), "Map should contain the inserted key");
//         assertSame(value, secondAccess.get(key), "Map should return the exact object that was inserted");
//     }

//     @Test
//     void getObjectMap_isIndependentBetweenInstances() {
//         ModelInterpretationContext anotherMic = new ModelInterpretationContext(mockContext);
//         Map<String, Object> map1 = mic.getObjectMap();
//         Map<String, Object> map2 = anotherMic.getObjectMap();
//         assertNotSame(map1, map2, "Each ModelInterpretationContext must have its own map instance");
//         // Populate the first map and verify the second remains unaffected
//         map1.put("first", "value");
//         assertTrue(map1.containsKey("first"));
//         assertFalse(map2.containsKey("first"), "The second context's map must stay untouched");
//     }

//     @Test
//     void copyConstructor_createsNewEmptyObjectMap() {
//         // Populate the original instance's map
//         mic.getObjectMap().put("origKey", "origValue");
//         // Create a copy using the copy‑constructor
//         ModelInterpretationContext copy = new ModelInterpretationContext(mic);
//         // The copy should have its own map that is initially empty (copy‑constructor does not clone objectMap)
//         Map<String, Object> originalMap = mic.getObjectMap();
//         Map<String, Object> copyMap = copy.getObjectMap();
//         assertNotSame(originalMap, copyMap, "Copy must have a distinct object map");
//         assertTrue(copyMap.isEmpty(), "Copy's object map should be empty after construction");
//         assertEquals(1, originalMap.size(), "Original map must retain its entry");
//     }

    /* --------------------------------------------------------------
     * Group: ObjectMap Retrieval
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("ObjectMap Retrieval – freshly created context returns null")
//     void objectMapRetrieval_initiallyNull() {
//         // No reflection manipulation – expect the internal field to be null.
//         assertNull(mic.getObjectMap(), "A freshly created ModelInterpretationContext should have a null objectMap");
//     }

//     @Test
//     @DisplayName("ObjectMap Retrieval – returns the exact empty HashMap set via reflection")
//     void objectMapRetrieval_returnsExactEmptyHashMap() {
//         Map<String, Object> emptyHashMap = new HashMap<>();
//         setObjectMap(mic, emptyHashMap);
//         Map<String, Object> result = mic.getObjectMap();
//         assertSame(emptyHashMap, result, "getObjectMap() must return the exact HashMap instance set via reflection");
//         assertTrue(result.isEmpty(), "The returned map should be empty");
//     }

//     @Test
//     @DisplayName("ObjectMap Retrieval – returns pre‑populated map with a single entry")
//     void objectMapRetrieval_returnsPrepopulatedMap() {
//         Map<String, Object> prepopulated = new HashMap<>();
//         prepopulated.put("testKey", "testValue");
//         setObjectMap(mic, prepopulated);
//         Map<String, Object> result = mic.getObjectMap();
//         assertSame(prepopulated, result, "Returned map must be the same instance set via reflection");
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertEquals("testValue", result.get("testKey"), "Map must contain the expected key/value pair");
//     }

//     @Test
//     @DisplayName("ObjectMap Retrieval – modifications through returned reference are reflected")
//     void objectMapRetrieval_modificationsReflected() {
//         Map<String, Object> map = new HashMap<>();
//         setObjectMap(mic, map);
//         // Obtain reference and modify it
//         Map<String, Object> returned = mic.getObjectMap();
//         returned.put("addedKey", "addedValue");
//         // Subsequent call must see the modification
//         Map<String, Object> secondCall = mic.getObjectMap();
//         assertSame(returned, secondCall, "Both calls must return the same map instance");
//         assertEquals("addedValue", secondCall.get("addedKey"), "Modification via the first reference must be visible on the second call");
//     }

    /* --------------------------------------------------------------
     * Group: ObjectMap Type Preservation
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("ObjectMap Type Preservation – LinkedHashMap instance is preserved")
//     void objectMapTypePreservation_linkedHashMap() {
//         Map<String, Object> linked = new LinkedHashMap<>();
//         setObjectMap(mic, linked);
//         Map<String, Object> result = mic.getObjectMap();
//         assertSame(linked, result, "LinkedHashMap instance must be preserved");
//         assertTrue(result instanceof LinkedHashMap, "Returned map should be a LinkedHashMap");
//     }

//     @Test
//     @DisplayName("ObjectMap Type Preservation – TreeMap instance is preserved")
//     void objectMapTypePreservation_treeMap() {
//         Map<String, Object> tree = new TreeMap<>();
//         setObjectMap(mic, tree);
//         Map<String, Object> result = mic.getObjectMap();
//         assertSame(tree, result, "TreeMap instance must be preserved");
//         assertTrue(result instanceof TreeMap, "Returned map should be a TreeMap");
//     }

    /* --------------------------------------------------------------
     * Group: ObjectMap Null Key/Value Handling
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("ObjectMap Null Key/Value Handling – map contains null key and null value")
//     void objectMapNullKeyValueHandling() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(null, null);
//         setObjectMap(mic, map);
//         Map<String, Object> result = mic.getObjectMap();
//         assertSame(map, result, "Returned map must be the same instance set via reflection");
//         assertTrue(result.containsKey(null), "Map must contain a null key");
//         assertNull(result.get(null), "Value for null key must be null");
//     }

    /* --------------------------------------------------------------
     * Group: ObjectMap Reassignment
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("ObjectMap Reassignment – field reflects new map after reassignment")
//     void objectMapReassignment_newInstanceAfterReplace() {
//         // First map with one entry
//         Map<String, Object> first = new HashMap<>();
//         first.put("firstKey", "firstValue");
//         setObjectMap(mic, first);
//         assertSame(first, mic.getObjectMap(), "Initial getObjectMap() must return the first map");
//         // Replace with a new empty map
//         Map<String, Object> second = new HashMap<>();
//         setObjectMap(mic, second);
//         assertSame(second, mic.getObjectMap(), "After reassignment, getObjectMap() must return the new map");
//         assertTrue(mic.getObjectMap().isEmpty(), "The new map should be empty");
//         assertFalse(mic.getObjectMap().containsKey("firstKey"), "The new map must not contain entries from the previous map");
//     }

    /* --------------------------------------------------------------
     * Group: ObjectMap Synchronized Wrapper
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("ObjectMap Synchronized Wrapper – returns the synchronized map instance")
//     void objectMapSynchronizedWrapper() {
//         Map<String, Object> syncMap = Collections.synchronizedMap(new HashMap<>());
//         setObjectMap(mic, syncMap);
//         Map<String, Object> result = mic.getObjectMap();
//         assertSame(syncMap, result, "The synchronized wrapper must be returned unchanged");
//         assertTrue(result.getClass().getName().contains("SynchronizedMap"), "Returned map should be a synchronized map wrapper");
//     }

    /* --------------------------------------------------------------
     * Group: ObjectMap Multiple Retrieval Consistency
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Multiple Retrieval Consistency – identical reference on repeated calls")
//     void multipleRetrieval_consistencyRepeatedCalls() {
//         Map<String, Object> map = new HashMap<>();
//         setObjectMap(mic, map);
//         Map<String, Object> first = mic.getObjectMap();
//         Map<String, Object> second = mic.getObjectMap();
//         Map<String, Object> third = mic.getObjectMap();
//         assertSame(first, second, "Second call must return the same reference as the first");
//         assertSame(first, third, "Third call must also return the same reference");
//     }

//     @Test
//     @DisplayName("Multiple Retrieval Consistency – reference stability after external modification")
//     void multipleRetrieval_consistencyAfterModification() {
//         Map<String, Object> map = new HashMap<>();
//         setObjectMap(mic, map);
//         Map<String, Object> before = mic.getObjectMap();
//         before.put("externalKey", "externalValue");
//         Map<String, Object> after = mic.getObjectMap();
//         assertSame(before, after, "Reference must stay identical after external modification");
//         assertEquals("externalValue", after.get("externalKey"), "Map must contain the entry added via the first reference");
//     }
}