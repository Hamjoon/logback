package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static ch.qos.logback.core.CoreConstants.FA_FILENAME_COLLISION_MAP;
import static ch.qos.logback.core.CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ContextBase_putObject_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase constructor calls initCollisionMaps(), which pre‑populates
        // the object map with the two collision‑map entries.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no side‑effects leak between tests
        context = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of("Normal key/value pair", "simpleKey", "simpleValue", "simpleValue"), // second put will be performed in test body
        Arguments.of("Overwrite existing key", "overwriteKey", "secondValue", "secondValue"));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(Arguments.of("Empty string key", "", "emptyKeyValue"), Arguments.of("Whitespace key", "   ", "whitespaceKeyValue"), Arguments.of("Unicode key", "ключ", "unicodeValue"));
    }

    @Test
    void putObjectStoresValue() {
        String key = "myKey";
        String value = "myValue";
        context.putObject(key, value);
        assertEquals(value, context.getObject(key), "putObject should make the value retrievable via getObject");
    }

    @Test
    void putObjectOverwritesExistingValue() {
        String key = "dupKey";
        String first = "first";
        String second = "second";
        context.putObject(key, first);
        assertEquals(first, context.getObject(key));
        context.putObject(key, second);
        assertEquals(second, context.getObject(key), "Subsequent putObject calls with the same key should overwrite the previous value");
    }

    @Test
    void putObjectRejectsNullKey() {
        assertThrows(NullPointerException.class, () -> context.putObject(null, "value"), "putObject should throw NPE when the key is null (ConcurrentHashMap does not permit null keys)");
    }

    @Test
    void putObjectRejectsNullValue() {
        assertThrows(NullPointerException.class, () -> context.putObject("someKey", null), "putObject should throw NPE when the value is null (ConcurrentHashMap does not permit null values)");
    }

    @Test
    void initCollisionMapsPopulatesExpectedObjects() {
        // The constructor invokes initCollisionMaps(), which should have placed two maps
        // into the object map under the well‑known keys.
        Object faMap = context.getObject(FA_FILENAME_COLLISION_MAP);
        Object rfaMap = context.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
        assertNotNull(faMap, "FA_FILENAME_COLLISION_MAP should be present after construction");
        assertTrue(faMap instanceof Map, "FA_FILENAME_COLLISION_MAP should be a Map instance");
        assertNotNull(rfaMap, "RFA_FILENAME_PATTERN_COLLISION_MAP should be present after construction");
        assertTrue(rfaMap instanceof Map, "RFA_FILENAME_PATTERN_COLLISION_MAP should be a Map instance");
        // Verify that they are empty HashMaps as created by initCollisionMaps()
        assertTrue(((Map<?, ?>) faMap).isEmpty(), "FA_FILENAME_COLLISION_MAP should be empty initially");
        assertTrue(((Map<?, ?>) rfaMap).isEmpty(), "RFA_FILENAME_PATTERN_COLLISION_MAP should be empty initially");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicFunctionalityProvider")
    void putObjectBasicFunctionality(String description, String key, Object value, Object expected) {
        // Act
        context.putObject(key, value);
        // Assert
        assertEquals(expected, context.getObject(key), description);
    }

    @Test
    void putObjectOverwriteVerification() {
        String key = "overwriteKey";
        context.putObject(key, "firstValue");
        assertEquals("firstValue", context.getObject(key));
        context.putObject(key, "secondValue");
        assertEquals("secondValue", context.getObject(key), "Second putObject should overwrite the first value");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeCaseProvider")
    void putObjectEdgeCases(String description, String key, String value) {
        context.putObject(key, value);
        assertEquals(value, context.getObject(key), description);
    }

    @Test
    void putObjectVeryLongKey() {
        String longKey = "a".repeat(5_000);
        String value = "largeKeyValue";
        context.putObject(longKey, value);
        assertEquals(value, context.getObject(longKey), "A very long key should be stored and retrievable");
    }

    @Test
    void putObjectLargeCollectionValue() {
        String key = "largeObjectKey";
        List<String> largeList = Collections.nCopies(10_000, "x");
        // Use a mutable list to ensure the stored reference is the same object
        List<String> mutableList = new ArrayList<>(largeList);
        context.putObject(key, mutableList);
        Object retrieved = context.getObject(key);
        assertTrue(retrieved instanceof List, "Retrieved object should be a List");
        List<?> retrievedList = (List<?>) retrieved;
        assertEquals(10_000, retrievedList.size(), "List size should be preserved");
        assertTrue(retrievedList.stream().allMatch("x"::equals), "All elements should be \"x\"");
    }

    @Test
    void putObjectStoresReferenceToMutableObject() {
        String key = "mutableKey";
        List<String> original = new ArrayList<>(List.of("initial"));
        context.putObject(key, original);
        // Mutate the original list after it has been stored
        original.add("added");
        @SuppressWarnings("unchecked")
        List<String> retrieved = (List<String>) context.getObject(key);
        assertEquals(List.of("initial", "added"), retrieved, "The stored reference should reflect external mutations");
    }

    @Test
    void putObjectAfterRemoval() {
        String key = "tempKey";
        context.putObject(key, "firstValue");
        assertEquals("firstValue", context.getObject(key));
        context.removeObject(key);
        assertNull(context.getObject(key), "Object should be removed");
        context.putObject(key, "secondValue");
        assertEquals("secondValue", context.getObject(key), "After removal, a new value should be stored correctly");
    }

    @Test
    void putObjectConcurrentUpdates() throws Exception {
        String key = "concurrentKey";
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable task1 = () -> {
            try {
                // wait for the signal to start
                startLatch.await();
                context.putObject(key, "thread1Value");
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable task2 = () -> {
            try {
                startLatch.await();
                context.putObject(key, "thread2Value");
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        executor.submit(task1);
        executor.submit(task2);
        // Release both threads simultaneously
        startLatch.countDown();
        // Wait for both to finish
        doneLatch.await();
        executor.shutdownNow();
        Object result = context.getObject(key);
        assertTrue(result.equals("thread1Value") || result.equals("thread2Value"), "Result should be one of the values supplied by the concurrent threads");
    }
}