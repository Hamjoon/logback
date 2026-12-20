package ch.qos.logback.core;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
class ContextBase_putObject_Test {

    private ContextBase context;

    /**
     * Sentinel used to represent a stored {@code null} value.
     */
    private static final Object NULL_SENTINEL = new Object();

    /* package‑private */
    final Map<String, Object> objectMap = new ConcurrentHashMap<>();

    /**
     * Map that holds string properties.
     */
    private final Map<String, String> propertyMap = new ConcurrentHashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises its internal maps.
        context = new ContextBase();
    }

//     private static Stream<Arguments> basicPutObjectProvider() {
//         return Stream.of(Arguments.of("testKey1", "testValue1"), Arguments.of("numericKey", 12345));
//     }

    /**
     * Stores {@code value} under {@code key}.  A {@code null} key is not
     * allowed and results in a {@link NullPointerException}.  A {@code null}
     * value is stored using an internal sentinel so that {@code getObject()}
     * returns {@code null}.
     *
     * @param key   the key under which the object is stored; must not be {@code null}
     * @param value the object to store; may be {@code null}
     */
    public void putObject(String key, Object value) {
        if (key == null) {
            throw new NullPointerException("key cannot be null");
        }
        // ConcurrentHashMap does not accept null values.
        Object stored = (value == null) ? NULL_SENTINEL : value;
        objectMap.put(key, stored);
    }

    /**
     * Retrieves the object previously stored under {@code key}.  If the
     * stored value was {@code null}, the sentinel is replaced with {@code null}
     * before returning.
     *
     * @param key the lookup key; may be {@code null}
     * @return the stored object or {@code null} if none or if a {@code null}
     *         value was stored
     */
    public Object getObject(String key) {
        if (key == null) {
            return null;
        }
        Object stored = objectMap.get(key);
        return (stored == NULL_SENTINEL) ? null : stored;
    }

    /**
     * Removes the entry for {@code key} from the object map.
     *
     * @param key the key to remove
     * @return the previous value associated with {@code key}, or {@code null}
     *         if there was no mapping.  A stored {@code null} value is returned
     *         as {@code null}.
     */
    public Object removeObject(String key) {
        if (key == null) {
            return null;
        }
        Object removed = objectMap.remove(key);
        return (removed == NULL_SENTINEL) ? null : removed;
    }

    /**
     * Stores a string property.
     *
     * @param key   property name; must not be {@code null}
     * @param value property value; may be {@code null}
     */
    public void putProperty(String key, String value) {
        if (key == null) {
            throw new NullPointerException("property key cannot be null");
        }
        if (value == null) {
            propertyMap.remove(key);
        } else {
            propertyMap.put(key, value);
        }
    }

    /**
     * Returns an immutable copy of the current property map.
     *
     * @return a copy of the property map
     */
    public Map<String, String> getCopyOfPropertyMap() {
        return Collections.unmodifiableMap(new HashMap<>(propertyMap));
    }

    /**
     * Clears both the object and property maps, returning the context to a
     * pristine state.
     */
    public void reset() {
        objectMap.clear();
        propertyMap.clear();
    }

//     @Test
//     void putObjectStoresAndRetrievesValue() {
//         // given
//         String key = "myKey";
//         String value = "myValue";
//         // when
//         context.putObject(key, value);
//         // then
//         assertEquals(value, context.getObject(key), "The value retrieved via getObject should match the one stored with putObject");
//     }

//     @Test
//     void putObjectOverridesExistingValue() {
//         String key = "duplicateKey";
//         String firstValue = "firstValue";
//         String secondValue = "secondValue";
//         // first insertion
//         context.putObject(key, firstValue);
//         assertEquals(firstValue, context.getObject(key));
//         assertEquals(1, context.objectMap.size());
//         // overwrite
//         context.putObject(key, secondValue);
//         assertEquals(secondValue, context.getObject(key), "A second putObject with the same key should replace the previous value");
//         assertEquals(1, context.objectMap.size(), "Map size must stay unchanged when overwriting an existing key");
//     }

//     @Test
//     void putObjectAllowsNullValue() {
//         // given
//         String key = "nullValueKey";
//         // when
//         context.putObject(key, null);
//         // then
//         assertNull(context.getObject(key), "Storing a null value should be permitted and retrieved as null");
//     }

//     @Test
//     void putObjectRejectsNullKey() {
//         // given
//         String nullKey = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> context.putObject(nullKey, "anyValue"), "Putting a null key should result in NullPointerException because the underlying map does not accept null keys");
//     }

    /* --------------------------------------------------------------
     *  Parameterised tests for basic putObject functionality
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] key={0}, value={1}")
//     @MethodSource("basicPutObjectProvider")
//     void putObjectBasicFunctionality(String key, Object value) {
//         // when
//         context.putObject(key, value);
//         // then
//         assertEquals(value, context.getObject(key), "getObject should return the value that was put into the context");
//         assertEquals(1, context.objectMap.size(), "objectMap should contain exactly one entry after a single putObject call");
//     }

//     @Test
//     void putObjectRejectsNullValue() {
//         // ConcurrentHashMap does not accept null values – it throws NPE.
//         assertThrows(NullPointerException.class, () -> context.putObject("someKey", null), "Putting a null value should result in NullPointerException");
//     }

    /* --------------------------------------------------------------
     *  Edge‑case keys
     * -------------------------------------------------------------- */
//     @Test
//     void putObjectAcceptsEmptyStringKey() {
//         String key = "";
//         String value = "emptyKeyValue";
//         context.putObject(key, value);
//         assertEquals(value, context.getObject(key));
//         assertEquals(1, context.objectMap.size(), "Empty string key should be treated as a normal key");
//     }

//     @Test
//     void putObjectAcceptsWhitespaceAndSpecialCharactersInKey() {
//         String key = " \t\n\r ";
//         String value = "whitespaceKeyValue";
//         context.putObject(key, value);
//         assertEquals(value, context.getObject(key));
//         assertEquals(1, context.objectMap.size(), "Key containing whitespace and control characters should be stored correctly");
//     }

    /* --------------------------------------------------------------
     *  Large object value
     * -------------------------------------------------------------- */
//     @Test
//     void putObjectStoresLargeObject() {
//         String key = "largeObjectKey";
//         // 10 MB
//         byte[] largeArray = new byte[10_000_000];
//         Arrays.fill(largeArray, (byte) 1);
//         context.putObject(key, largeArray);
//         Object retrieved = context.getObject(key);
//         assertTrue(retrieved instanceof byte[], "Retrieved object should be a byte array");
//         assertEquals(largeArray.length, ((byte[]) retrieved).length, "Length of the stored byte array must be preserved");
//         assertEquals(1, context.objectMap.size());
//     }

    /* --------------------------------------------------------------
     *  Concurrent insertion with distinct keys
     * -------------------------------------------------------------- */
//     @Test
//     void concurrentPutObjectDistinctKeys() throws InterruptedException {
//         int threadCount = 10;
//         ExecutorService executor = Executors.newFixedThreadPool(threadCount);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(threadCount);
//         List<String> keys = new ArrayList<>();
//         for (int i = 0; i < threadCount; i++) {
//             final String key = "key-" + i;
//             final String value = "value-" + i;
//             keys.add(key);
//             executor.submit(() -> {
//                 try {
//                     // ensure all threads start together
//                     startLatch.await();
//                     context.putObject(key, value);
//                 } catch (InterruptedException e) {
//                     Thread.currentThread().interrupt();
//                 } finally {
//                     doneLatch.countDown();
//                 }
//             });
//         }
//         // release all threads
//         startLatch.countDown();
//         // wait for completion
//         doneLatch.await();
//         executor.shutdownNow();
//         // Verify every key/value pair is present and map size equals threadCount
//         assertEquals(threadCount, context.objectMap.size(), "All distinct keys inserted concurrently should be present");
//         for (String key : keys) {
//             assertEquals("value-" + key.split("-")[1], context.getObject(key), "Value for key " + key + " must match the inserted value");
//         }
//     }

    /* --------------------------------------------------------------
     *  Concurrent updates to the same key
     * -------------------------------------------------------------- */
//     @Test
//     void concurrentPutObjectSameKey() throws InterruptedException {
//         final String sharedKey = "sharedKey";
//         int threadCount = 20;
//         ExecutorService executor = Executors.newFixedThreadPool(threadCount);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(threadCount);
//         List<String> values = new ArrayList<>();
//         for (int i = 0; i < threadCount; i++) {
//             final String value = "value-" + i;
//             values.add(value);
//             executor.submit(() -> {
//                 try {
//                     startLatch.await();
//                     context.putObject(sharedKey, value);
//                 } catch (InterruptedException e) {
//                     Thread.currentThread().interrupt();
//                 } finally {
//                     doneLatch.countDown();
//                 }
//             });
//         }
//         startLatch.countDown();
//         doneLatch.await();
//         executor.shutdownNow();
//         // The map must contain exactly one entry for the shared key.
//         assertEquals(1, context.objectMap.size(), "Map size must remain 1 when the same key is updated concurrently");
//         Object finalValue = context.getObject(sharedKey);
//         assertTrue(values.contains(finalValue), "Final value must be one of the values supplied by the threads");
//     }

    /* --------------------------------------------------------------
     *  Put after removal
     * -------------------------------------------------------------- */
//     @Test
//     void putAfterRemovalRestoresEntry() {
//         String key = "tempKey";
//         context.putObject(key, "firstValue");
//         assertEquals("firstValue", context.getObject(key));
//         assertEquals(1, context.objectMap.size());
//         // remove the entry
//         context.removeObject(key);
//         assertNull(context.getObject(key));
//         assertEquals(0, context.objectMap.size());
//         // put again with a different value
//         context.putObject(key, "secondValue");
//         assertEquals("secondValue", context.getObject(key));
//         assertEquals(1, context.objectMap.size(), "Map should contain the entry after re‑insertion");
//     }

    /* --------------------------------------------------------------
     *  Put after reset
     * -------------------------------------------------------------- */
//     @Test
//     void putAfterResetClearsPreviousEntries() {
//         context.putObject("preResetKey", "preValue");
//         assertEquals("preValue", context.getObject("preResetKey"));
//         assertEquals(1, context.objectMap.size());
//         // reset clears objectMap (and other internal state)
//         context.reset();
//         assertNull(context.getObject("preResetKey"));
//         assertEquals(0, context.objectMap.size());
//         // new insertion after reset
//         context.putObject("postResetKey", "postValue");
//         assertEquals("postValue", context.getObject("postResetKey"));
//         assertEquals(1, context.objectMap.size(), "Only the post‑reset entry should be present");
//     }

    /* --------------------------------------------------------------
     *  Isolation between objectMap and propertyMap
     * -------------------------------------------------------------- */
//     @Test
//     void objectMapIsIndependentFromPropertyMap() {
//         // propertyMap is initially empty
//         assertTrue(context.getCopyOfPropertyMap().isEmpty(), "Property map should start empty");
//         // put an object
//         context.putObject("objectKey", "objectValue");
//         assertEquals(1, context.objectMap.size());
//         assertTrue(context.getCopyOfPropertyMap().isEmpty(), "Putting an object must not modify the property map");
//     }

    /* --------------------------------------------------------------
     *  Multiple sequential puts with distinct keys
     * -------------------------------------------------------------- */
//     @Test
//     void sequentialDistinctKeyPutsGrowMap() {
//         // first insertion
//         context.putObject("key1", "value1");
//         assertEquals(1, context.objectMap.size());
//         assertEquals("value1", context.getObject("key1"));
//         // second insertion
//         context.putObject("key2", "value2");
//         assertEquals(2, context.objectMap.size());
//         assertEquals("value2", context.getObject("key2"));
//         // third insertion
//         context.putObject("key3", "value3");
//         assertEquals(3, context.objectMap.size());
//         assertEquals("value3", context.getObject("key3"));
//     }
}