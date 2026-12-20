package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

class ContextBase_getCopyOfPropertyMap_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initializes the internal maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; ContextBase does not hold external resources.
        context = null;
    }

    @Test
    void getCopyOfPropertyMap_returnsEmptyMapWhenNoProperties() {
        // Given: a freshly created ContextBase with no properties set
        // When
        Map<String, String> copy = context.getCopyOfPropertyMap();
        // Then
        assertNotNull(copy, "The returned map should never be null");
        assertTrue(copy.isEmpty(), "The map should be empty when no properties have been added");
    }

    @Test
    void getCopyOfPropertyMap_returnsCopyContainingAllProperties() {
        // Given
        context.putProperty("key1", "value1");
        context.putProperty("key2", "value2");
        context.putProperty("key3", "value3");
        // When
        Map<String, String> copy = context.getCopyOfPropertyMap();
        // Then
        assertNotNull(copy, "Returned map must not be null");
        assertEquals(3, copy.size(), "Returned map should contain exactly 3 entries");
        assertEquals("value1", copy.get("key1"));
        assertEquals("value2", copy.get("key2"));
        assertEquals("value3", copy.get("key3"));
    }

    @Test
    void getCopyOfPropertyMap_returnsNewInstanceEachCall() {
        // Given
        context.putProperty("alpha", "A");
        // When
        Map<String, String> firstCopy = context.getCopyOfPropertyMap();
        Map<String, String> secondCopy = context.getCopyOfPropertyMap();
        // Then
        assertNotSame(firstCopy, secondCopy, "Each invocation should return a new map instance");
        // Mutating one copy must not affect the other nor the original property map
        firstCopy.put("beta", "B");
        assertNull(context.getProperty("beta"), "Original context must not see modifications to the copy");
        assertNull(secondCopy.get("beta"), "Subsequent copies must not contain modifications made to previous copies");
    }

    @Test
    void getCopyOfPropertyMap_isIndependentFromOriginalMap() {
        // Given
        context.putProperty("origKey", "origValue");
        // When
        Map<String, String> copy = context.getCopyOfPropertyMap();
        // Mutate the copy
        copy.put("origKey", "newValue");
        copy.put("newKey", "newValue");
        // Then
        // Original context should remain unchanged
        assertEquals("origValue", context.getProperty("origKey"), "Changing the copy must not alter the original property value");
        assertNull(context.getProperty("newKey"), "Adding new entries to the copy must not affect the original map");
    }

    @Test
    void getCopyOfPropertyMap_overwritesExistingKeyWithLatestValue() {
        // Given: same key added twice with different values
        context.putProperty("env", "dev");
        context.putProperty("env", "prod");
        // When
        Map<String, String> copy = context.getCopyOfPropertyMap();
        // Then
        assertEquals(1, copy.size(), "Only one entry should exist for the overwritten key");
        assertEquals("prod", copy.get("env"), "The value must be the latest one put into the context");
    }

    @Test
    void getCopyOfPropertyMap_preservesNullValue() {
        // Given a property with a null value
        context.putProperty("optional", null);
        // When
        Map<String, String> copy = context.getCopyOfPropertyMap();
        // Then
        assertTrue(copy.containsKey("optional"), "The map must contain the key even if its value is null");
        assertNull(copy.get("optional"), "The value associated with the key must be null");
        assertNull(context.getProperty("optional"), "Context.getProperty should also return null for that key");
    }

    @Test
    void getCopyOfPropertyMap_isEmptyAfterReset() {
        // Populate the context
        context.putProperty("k1", "v1");
        context.putProperty("k2", "v2");
        context.putProperty("k3", "v3");
        // Reset clears internal state
        context.reset();
        // When
        Map<String, String> copy = context.getCopyOfPropertyMap();
        // Then
        assertNotNull(copy, "Returned map must never be null");
        assertTrue(copy.isEmpty(), "After reset the property map should be empty");
    }

    @Test
    void getCopyOfPropertyMap_handlesLargeNumberOfEntries() {
        // Insert 1000 distinct properties
        int total = 1000;
        for (int i = 0; i < total; i++) {
            context.putProperty("key" + i, "value" + i);
        }
        // When
        Map<String, String> copy = context.getCopyOfPropertyMap();
        // Then
        assertEquals(total, copy.size(), "The copy should contain exactly " + total + " entries");
        // Sample a few random keys to ensure correctness
        assertEquals("value0", copy.get("key0"));
        assertEquals("value499", copy.get("key499"));
        assertEquals("value999", copy.get("key999"));
    }

    @Test
    void getCopyOfPropertyMap_multipleIndependentCopies() {
        // Initial properties
        context.putProperty("a", "1");
        context.putProperty("b", "2");
        // First snapshot
        Map<String, String> copy1 = context.getCopyOfPropertyMap();
        // Add a new property after first snapshot
        context.putProperty("c", "3");
        // Second snapshot
        Map<String, String> copy2 = context.getCopyOfPropertyMap();
        // Mutate first copy
        copy1.put("d", "4");
        // Verify first copy reflects state at time of creation + its own mutation
        assertEquals(Set.of("a", "b", "d"), copy1.keySet());
        assertEquals("1", copy1.get("a"));
        assertEquals("2", copy1.get("b"));
        assertEquals("4", copy1.get("d"));
        assertNull(copy1.get("c"));
        // Verify second copy reflects later state but not the mutation of copy1
        assertEquals(Set.of("a", "b", "c"), copy2.keySet());
        assertEquals("1", copy2.get("a"));
        assertEquals("2", copy2.get("b"));
        assertEquals("3", copy2.get("c"));
        assertNull(copy2.get("d"));
        // Original context must not contain the key added only to copy1
        assertNull(context.getProperty("d"));
    }

    @Test
    void getCopyOfPropertyMap_concurrentModificationMayThrowException() throws Exception {
        // This test attempts to provoke a ConcurrentModificationException by
        // mutating the internal map while another thread is copying it.
        // Because the outcome is nondeterministic, we repeat the operation
        // several times and succeed if the exception is observed at least once.
        final int attempts = 20;
        final AtomicBoolean exceptionObserved = new AtomicBoolean(false);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            for (int i = 0; i < attempts && !exceptionObserved.get(); i++) {
                // Reset context for each attempt
                context = new ContextBase();
                // Thread that continuously adds entries
                Runnable writer = () -> {
                    int counter = 0;
                    while (!Thread.currentThread().isInterrupted()) {
                        context.putProperty("key-" + counter, "value-" + counter);
                        counter++;
                    }
                };
                // Start writer
                Future<?> writerFuture = executor.submit(writer);
                // Give writer a tiny head‑start
                Thread.sleep(5);
                // Thread that performs the copy
                Callable<Void> copier = () -> {
                    // The copy constructor of HashMap iterates over the map;
                    // if the map is modified concurrently, a CME may be thrown.
                    context.getCopyOfPropertyMap();
                    return null;
                };
                try {
                    // Execute copier and capture any exception
                    Future<Void> copierFuture = executor.submit(copier);
                    copierFuture.get(100, TimeUnit.MILLISECONDS);
                } catch (ExecutionException ee) {
                    if (ee.getCause() instanceof ConcurrentModificationException) {
                        exceptionObserved.set(true);
                    }
                } finally {
                    // Stop writer
                    writerFuture.cancel(true);
                }
            }
        } finally {
            executor.shutdownNow();
        }
        // The test passes if at least one ConcurrentModificationException was observed.
        assertTrue(exceptionObserved.get(), "Expected a ConcurrentModificationException due to concurrent modifications");
    }

    @Test
    void getCopyOfPropertyMap_throwsNullPointerExceptionWhenInternalMapIsNull() throws Exception {
        // Use reflection to set the private field 'propertyMap' to null.
        Field mapField = ContextBase.class.getDeclaredField("propertyMap");
        mapField.setAccessible(true);
        mapField.set(context, null);
        // The constructor of HashMap will receive null and throw NPE.
        assertThrows(NullPointerException.class, () -> context.getCopyOfPropertyMap(), "Calling getCopyOfPropertyMap when internal map is null should throw NPE");
    }
}