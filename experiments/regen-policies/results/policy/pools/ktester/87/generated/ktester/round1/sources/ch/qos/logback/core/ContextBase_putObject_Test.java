package ch.qos.logback.core;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextBase_putObject_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Use the plain ContextBase – its constructor already calls initCollisionMaps().
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference; not strictly required but keeps the pattern consistent.
        context = null;
    }

    /**
     * Provides a stream of edge‑case arguments: empty key, empty value,
     * whitespace‑containing key, special‑character key, and a very long key/value.
     */
    private static Stream<Arguments> edgeCaseProvider() {
        String longKey = "k".repeat(10_000);
        String longValue = "v".repeat(10_000);
        return Stream.of(// empty string as key
        Arguments.of("", "emptyKeyValue"), // empty string as value
        Arguments.of("regularKey", ""), // whitespace in key
        Arguments.of("whitespace key", "valueWithSpace"), // special characters in key
        Arguments.of("special!@#$%^&*()_+Key", "specialValue"), // very long key/value
        Arguments.of(longKey, longValue));
    }

    @Test
    void putObjectStoresNewEntry() {
        String key = "myKey";
        String value = "myValue";
        // pre‑condition: the key is not present
        assertNull(context.getObject(key));
        // act
        context.putObject(key, value);
        // post‑condition: the value can be retrieved via getObject
        assertEquals(value, context.getObject(key));
    }

    @Test
    void putObjectOverwritesExistingEntry() {
        String key = "dupKey";
        String firstValue = "first";
        String secondValue = "second";
        context.putObject(key, firstValue);
        assertEquals(firstValue, context.getObject(key));
        // overwrite
        context.putObject(key, secondValue);
        assertEquals(secondValue, context.getObject(key));
    }

    @Test
    void putObjectRejectsNullKey() {
        // ConcurrentHashMap throws NPE for null keys.
        assertThrows(NullPointerException.class, () -> context.putObject(null, "any"));
    }

    @Test
    void initCollisionMapsPopulatesExpectedObjects() {
        // The constructor calls initCollisionMaps(), which puts two entries.
        Object faMap = context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
        Object rfaMap = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
        assertNotNull(faMap, "FA_FILENAME_COLLISION_MAP should be present after construction");
        assertNotNull(rfaMap, "RFA_FILENAME_PATTERN_COLLISION_MAP should be present after construction");
        // Verify the concrete types (as per the implementation).
        assertTrue(faMap instanceof Map, "FA map should be a Map");
        assertTrue(rfaMap instanceof Map, "RFA map should be a Map");
        // The maps should be empty initially.
        assertTrue(((Map<?, ?>) faMap).isEmpty(), "FA map should be empty");
        assertTrue(((Map<?, ?>) rfaMap).isEmpty(), "RFA map should be empty");
    }

    @Test
    void putObjectRejectsNullValue() {
        assertThrows(NullPointerException.class, () -> context.putObject("someKey", null), "ConcurrentHashMap should reject a null value");
    }

    @Test
    void putObjectIsThreadSafeWhenUsedConcurrently() throws InterruptedException {
        final int threadCount = 20;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            final String key = "concurrentKey-" + i;
            final String value = "value-" + i;
            executor.submit(() -> {
                try {
                    // synchronize start
                    startLatch.await();
                    context.putObject(key, value);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads at once
        startLatch.countDown();
        // Wait for all to finish (or timeout after 5 seconds)
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish in time");
        // Verify every entry is present
        for (int i = 0; i < threadCount; i++) {
            String key = "concurrentKey-" + i;
            String expected = "value-" + i;
            assertEquals(expected, context.getObject(key), "Value for key '" + key + "' must be stored correctly under concurrent access");
        }
        executor.shutdownNow();
    }

    @ParameterizedTest(name = "putObject with key=''{0}'' and value=''{1}''")
    @MethodSource("edgeCaseProvider")
    void putObjectHandlesEdgeCases(String key, String value) {
        // Act
        context.putObject(key, value);
        // Assert
        assertEquals(value, context.getObject(key), () -> "Stored value must be retrievable for key: [" + key + "]");
    }

    @Test
    void internalObjectMapReflectsPutObject() throws Exception {
        // Using reflection to access the package‑private field for verification.
        // This does not break encapsulation because the test is in the same package.
        java.lang.reflect.Field mapField = ContextBase.class.getDeclaredField("objectMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<String, Object> internalMap = (ConcurrentHashMap<String, Object>) mapField.get(context);
        String key = "reflectionKey";
        String value = "reflectionValue";
        context.putObject(key, value);
        assertTrue(internalMap.containsKey(key), "Internal map should contain the new key");
        assertEquals(value, internalMap.get(key), "Internal map should store the correct value");
    }
}
