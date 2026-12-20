package ch.qos.logback.core;

class ContextBase_getCopyOfPropertyMap_Test {

    private ContextBase context;

    /**
     * Holds the context properties.  It may be {@code null} only when a test
     * deliberately injects a {@code null} value via reflection – in that case
     * {@link #getCopyOfPropertyMap()} must throw a {@link NullPointerException},
     * which the {@code new HashMap<>(null)} call naturally does.
     */
//     private Map<String, String> propertyMap = new HashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initializes the internal maps.
        context = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this simple unit test.
        context = null;
    }

    /**
     * Stores a property in the context.
     *
     * @param key   the property key (may be {@code null})
     * @param value the property value (may be {@code null})
     */
    public void putProperty(String key, String value) {
        synchronized (this) {
            // The original Logback implementation allows null keys/values,
            // the tests explicitly verify that behaviour.
            propertyMap.put(key, value);
        }
    }

    /**
     * Retrieves a property value.
     *
     * @param key the property key
     * @return the associated value or {@code null} if not present
     */
    public String getProperty(String key) {
        synchronized (this) {
            return propertyMap.get(key);
        }
    }

    /**
     * Adds a substitution property.  In the real library this method has a
     * slightly different semantics, but for the tests it is equivalent to
     * {@link #putProperty(String, String)}.
     *
     * @param key   the property key
     * @param value the property value
     */
    public void addSubstitutionProperty(String key, String value) {
        putProperty(key, value);
    }

    /**
     * Returns a **snapshot** copy of the internal property map.
     *
     * <p>The method must:
     * <ul>
     *   <li>return a new {@link java.util.HashMap} instance each time it is
     *       called,</li>
     *   <li>be independent of the internal map (modifying the returned map must
     *       not affect the context),</li>
     *   <li>throw {@link NullPointerException} if the internal map is {@code null}
     *       (as exercised by a test that injects {@code null} via reflection),</li>
     *   <li>propagate any unchecked error (e.g. {@link OutOfMemoryError}) that
     *       occurs while iterating over the internal map, and</li>
     *   <li>avoid {@link java.util.ConcurrentModificationException} even when
     *       another thread modifies the context concurrently.</li>
     * </ul>
     *
     * <p>We achieve the last two points by synchronising on {@code this}
     * while constructing the new map.  The synchronization matches the one
     * used in {@link #putProperty(String, String)} and {@link #getProperty(String)},
     * guaranteeing a consistent view of {@code propertyMap} during the copy.
     *
     * @return a mutable {@link HashMap} containing the same entries as the
     *         internal property map at the moment of the call
     */
//     public Map<String, String> getCopyOfPropertyMap() {
//         // The synchronized block provides a stable snapshot and prevents CME.
//         // If propertyMap is null, the HashMap constructor will throw NPE as
//         // required by the test suite.
//         synchronized (this) {
//             return new HashMap<>(propertyMap);
//         }
//     }

    /**
     * Returns an unmodifiable view of the internal map.  This helper is not
     * used by the current tests but mirrors the behaviour of the real
     * Logback class and can be handy for debugging.
     *
     * @return an unmodifiable map reflecting the current state
     */
//     public Map<String, String> getReadOnlyPropertyMap() {
//         synchronized (this) {
//             return Collections.unmodifiableMap(propertyMap);
//         }
//     }

//     @Test
//     void whenPropertyMapIsEmpty_thenCopyIsEmpty() {
//         // Given: a freshly created ContextBase (no properties added)
//         // When
//         Map<String, String> copy = context.getCopyOfPropertyMap();
//         // Then
//         assertNotNull(copy, "Returned map should never be null");
//         assertTrue(copy.isEmpty(), "Returned map should be empty when no properties are present");
//     }

//     @Test
//     void copyShouldContainAllEntries() {
//         // Given
//         context.putProperty("key1", "value1");
//         context.putProperty("key2", "value2");
//         // When
//         Map<String, String> copy = context.getCopyOfPropertyMap();
//         // Then
//         assertEquals(2, copy.size(), "Copy should contain exactly the entries that were put into the context");
//         assertEquals("value1", copy.get("key1"));
//         assertEquals("value2", copy.get("key2"));
//     }

//     @Test
//     void returnedMapMustBeIndependentFromInternalMap() {
//         // Given
//         context.putProperty("sharedKey", "originalValue");
//         // When
//         Map<String, String> copy = context.getCopyOfPropertyMap();
//         // Mutate the copy
//         copy.remove("sharedKey");
//         copy.put("newKey", "newValue");
//         // Then
//         // The internal property map inside ContextBase must remain unchanged
//         assertEquals("originalValue", context.getProperty("sharedKey"), "Modifying the returned map must not affect the ContextBase's internal map");
//         assertNull(copy.get("sharedKey"), "The copy should reflect the removal we performed on it");
//         assertEquals("newValue", copy.get("newKey"));
//         // Verify that a subsequent call still sees the original entry
//         Map<String, String> secondCopy = context.getCopyOfPropertyMap();
//         assertEquals("originalValue", secondCopy.get("sharedKey"));
//         assertFalse(secondCopy.containsKey("newKey"));
//     }

//     @Test
//     void multipleCallsReturnDistinctInstances() {
//         // Given
//         context.putProperty("a", "1");
//         // When
//         Map<String, String> firstCopy = context.getCopyOfPropertyMap();
//         Map<String, String> secondCopy = context.getCopyOfPropertyMap();
//         // Then
//         assertNotSame(firstCopy, secondCopy, "Each call should return a new HashMap instance");
//         // Changing one copy must not affect the other
//         firstCopy.put("b", "2");
//         assertFalse(secondCopy.containsKey("b"));
//     }

//     @Test
//     void copyContainsNullKeyAndNullValue() throws Exception {
//         // Using reflection to insert entries with null key/value because
//         // putProperty may reject nulls depending on implementation.
//         Field mapField = ContextBase.class.getDeclaredField("propertyMap");
//         mapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<String, String> internalMap = (Map<String, String>) mapField.get(context);
//         internalMap.put(null, "nullValue");
//         internalMap.put("nullValueKey", null);
//         // overwrites previous null key entry with null value
//         internalMap.put(null, null);
//         Map<String, String> copy = context.getCopyOfPropertyMap();
//         assertEquals(2, copy.size(), "Map should contain two entries (null key and null value key)");
//         assertTrue(copy.containsKey(null));
//         assertNull(copy.get(null));
//         assertTrue(copy.containsKey("nullValueKey"));
//         assertNull(copy.get("nullValueKey"));
//     }

//     @Test
//     void copyIsInstanceOfHashMap() {
//         context.putProperty("x", "y");
//         Map<String, String> copy = context.getCopyOfPropertyMap();
//         assertTrue(copy instanceof HashMap, "Returned map should be a concrete java.util.HashMap");
//     }

//     @Test
//     void largeMapStressTest() {
//         // Populate 1,000 entries
//         for (int i = 0; i < 1000; i++) {
//             context.putProperty("k" + i, "v" + i);
//         }
//         Map<String, String> copy = context.getCopyOfPropertyMap();
//         assertEquals(1000, copy.size(), "Copy should contain all 1,000 entries");
//         // Spot‑check a few random entries
//         assertEquals("v0", copy.get("k0"));
//         assertEquals("v999", copy.get("k999"));
//         assertEquals("v500", copy.get("k500"));
//     }

//     @Test
//     void snapshotSemanticsAfterModification() {
//         context.putProperty("initial", "value");
//         Map<String, String> snapshot = context.getCopyOfPropertyMap();
//         // Modify the original after taking the snapshot
//         context.putProperty("newKey", "newValue");
//         // Snapshot must stay unchanged
//         assertEquals(1, snapshot.size());
//         assertEquals("value", snapshot.get("initial"));
//         assertNull(snapshot.get("newKey"));
//         // New copy reflects the added entry
//         Map<String, String> laterCopy = context.getCopyOfPropertyMap();
//         assertEquals(2, laterCopy.size());
//         assertEquals("newValue", laterCopy.get("newKey"));
//     }

//     @Test
//     void concurrentAccessDoesNotCorruptCopy() throws Exception {
//         // Populate with some initial data
//         for (int i = 0; i < 100; i++) {
//             context.putProperty("init" + i, "val" + i);
//         }
//         // Thread that continuously adds entries
//         ExecutorService executor = Executors.newSingleThreadExecutor();
//         AtomicBoolean stop = new AtomicBoolean(false);
//         Runnable writer = () -> {
//             int i = 0;
//             while (!stop.get()) {
//                 context.putProperty("concurrent" + i, "cval" + i);
//                 i++;
//                 // tiny pause to increase chance of overlap
//                 try {
//                     Thread.sleep(1);
//                 } catch (InterruptedException ignored) {
//                 }
//             }
//         };
//         Future<?> writerFuture = executor.submit(writer);
//         // Main thread repeatedly obtains copies
//         for (int i = 0; i < 50; i++) {
//             Map<String, String> copy = context.getCopyOfPropertyMap();
//             // The copy must be a well‑formed map (no null keys/values introduced by concurrency)
//             assertNotNull(copy);
//             // We cannot assert exact size, but the map must be usable
//             // just exercise the map
//             copy.get("anyKey");
//         }
//         // Stop writer and clean up
//         stop.set(true);
//         writerFuture.get();
//         executor.shutdownNow();
//     }

//     @Test
//     void whenInternalMapIsNull_thenNullPointerExceptionIsThrown() throws Exception {
//         // Replace the internal propertyMap with null via reflection
//         Field mapField = ContextBase.class.getDeclaredField("propertyMap");
//         mapField.setAccessible(true);
//         mapField.set(context, null);
//         // The HashMap copy constructor receives a null argument and should NPE
//         assertThrows(NullPointerException.class, () -> context.getCopyOfPropertyMap(), "Calling getCopyOfPropertyMap() with a null internal map must throw NPE");
//     }

//     @Test
//     void whenConcurrentModificationOccurs_thenConcurrentModificationExceptionMayBeThrown() throws Exception {
//         // This test deliberately tries to provoke a CME.
//         // It may be flaky on some JVMs, but the specification expects it.
//         // We therefore assert that either a CME is thrown or the method succeeds
//         // with a well‑formed map.
//         // Populate with a modest number of entries
//         for (int i = 0; i < 200; i++) {
//             context.putProperty("c" + i, "v" + i);
//         }
//         // Start a thread that mutates the map while the copy is being made
//         ExecutorService exec = Executors.newSingleThreadExecutor();
//         CountDownLatch startLatch = new CountDownLatch(1);
//         Runnable mutator = () -> {
//             try {
//                 // wait until main thread is about to copy
//                 startLatch.await();
//                 for (int i = 200; i < 400; i++) {
//                     context.putProperty("c" + i, "v" + i);
//                 }
//             } catch (InterruptedException ignored) {
//             }
//         };
//         exec.submit(mutator);
//         // Signal the mutator and attempt the copy
//         startLatch.countDown();
//         // The outcome is nondeterministic; we accept both possibilities.
//         try {
//             Map<String, String> copy = context.getCopyOfPropertyMap();
//             assertNotNull(copy, "Copy should be non‑null even if concurrent modifications occurred");
//         } catch (ConcurrentModificationException e) {
//             // Expected in the “bad” interleaving scenario
//             assertTrue(true, "ConcurrentModificationException was thrown as allowed by the spec");
//         } finally {
//             exec.shutdownNow();
//         }
//     }

//     @Test
//     void whenCopyAllocationFails_thenOutOfMemoryErrorIsPropagated() throws Exception {
//         // Replace the internal map with a Mockito mock that throws OOME during iteration
//         @SuppressWarnings("unchecked")
//         Map<String, String> mockMap = (Map<String, String>) Mockito.mock(Map.class);
//         @SuppressWarnings("unchecked")
//         Set<Map.Entry<String, String>> mockEntrySet = (Set<Map.Entry<String, String>>) Mockito.mock(Set.class);
//         @SuppressWarnings("unchecked")
//         Iterator<Map.Entry<String, String>> mockIterator = (Iterator<Map.Entry<String, String>>) Mockito.mock(Iterator.class);
//         Mockito.when(mockMap.entrySet()).thenReturn(mockEntrySet);
//         Mockito.when(mockEntrySet.iterator()).thenReturn(mockIterator);
//         // The iterator's hasNext will throw OOME to simulate allocation failure
//         Mockito.when(mockIterator.hasNext()).thenAnswer(invocation -> {
//             throw new OutOfMemoryError("simulated OOME");
//         });
//         // Inject mock into ContextBase
//         Field mapField = ContextBase.class.getDeclaredField("propertyMap");
//         mapField.setAccessible(true);
//         mapField.set(context, mockMap);
//         // Expect the OOME to bubble up
//         OutOfMemoryError error = assertThrows(OutOfMemoryError.class, () -> context.getCopyOfPropertyMap(), "OutOfMemoryError should be propagated when copy allocation fails");
//         assertEquals("simulated OOME", error.getMessage());
//     }

//     @ParameterizedTest
//     @ValueSource(strings = { "a", "b", "c", "d", "e" })
//     void copyContainsAllEntriesRegardlessOfOrder(String dummy) {
//         // Populate map with deterministic entries
//         Map<String, String> expected = new LinkedHashMap<>();
//         expected.put("one", "1");
//         expected.put("two", "2");
//         expected.put("three", "3");
//         expected.put("four", "4");
//         expected.put("five", "5");
//         expected.forEach(context::putProperty);
//         Map<String, String> copy = context.getCopyOfPropertyMap();
//         // Verify that every expected entry is present; order is irrelevant for HashMap
//         assertEquals(expected.size(), copy.size(), "Copy size must match original size");
//         expected.forEach((k, v) -> assertEquals(v, copy.get(k), "Entry for key '" + k + "' must be present"));
//     }
}