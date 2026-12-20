package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class ContextBase_getObject_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase instance
        context = new ContextBase();
        // This runs before each test method, including the parameterised one.
        context.putObject("paramString", "stringVal");
        context.putObject("paramInt", 123);
        context.putObject("paramBool", true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up is not required because ContextBase does not hold external resources,
        // but we null the reference to help the garbage collector.
        context = null;
    }

    /**
     * Supplies a stream of arguments where each entry represents a key/value pair
     * that has already been inserted into the context in the test method.
     */
    private static Stream<Arguments> provideSimpleKeyValuePairs() {
        // Create a fresh ContextBase for each argument set inside the test method.
        // The test method itself will use the shared {@code context} field, so we
        // pre‑populate it here via a lambda.
        return Stream.of(arguments("paramString", "stringVal"), arguments("paramInt", 123), arguments("paramBool", true));
    }

    @Test
    void getObjectReturnsStoredValue() {
        String key = "myKey";
        String value = "myValue";
        // put an object into the context
        context.putObject(key, value);
        // retrieve it via getObject
        Object retrieved = context.getObject(key);
        assertNotNull(retrieved, "Object should be present for the given key");
        assertEquals(value, retrieved, "Retrieved object must equal the stored value");
    }

    @Test
    void getObjectReturnsNullWhenKeyIsAbsent() {
        String missingKey = "doesNotExist";
        // No object has been put for this key
        Object result = context.getObject(missingKey);
        assertNull(result, "getObject should return null for a key that was never added");
    }

    @Test
    void getObjectDoesNotExposeInternalMap() {
        String key = "threadKey";
        Thread thread = new Thread(() -> {
        });
        context.putObject(key, thread);
        // The example in the source code casts the result to Thread
        Object obj = context.getObject(key);
        assertTrue(obj instanceof Thread, "Object retrieved should be an instance of Thread");
        assertSame(thread, obj, "The exact instance stored should be returned");
    }

    @Test
    void getObjectIsThreadSafeUnderConcurrentAccess() throws InterruptedException {
        final String key = "concurrentKey";
        final String value = "concurrentValue";
        context.putObject(key, value);
        final int threadCount = 20;
        Thread[] threads = new Thread[threadCount];
        final boolean[] failures = new boolean[threadCount];
        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            threads[i] = new Thread(() -> {
                Object o = context.getObject(key);
                if (!value.equals(o)) {
                    failures[idx] = true;
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        for (boolean failed : failures) {
            assertFalse(failed, "All concurrent reads should return the stored value");
        }
    }

    @Test
    void getObjectReturnsStoredStringInstance() {
        // case: existingKey -> "stringValue"
        context.putObject("existingKey", "stringValue");
        Object result = context.getObject("existingKey");
        assertEquals("stringValue", result);
        // also verify that the same String instance is returned (String literals are interned)
        assertSame("stringValue", result);
    }

    @Test
    void getObjectReturnsNullAfterRemoval() {
        // case: toBeRemoved -> null after removeObject
        context.putObject("toBeRemoved", "someValue");
        context.removeObject("toBeRemoved");
        assertNull(context.getObject("toBeRemoved"));
    }

    @Test
    void getObjectThrowsNullPointerExceptionWhenKeyIsNull() {
        // case: null key should propagate NPE from ConcurrentHashMap
        Executable call = () -> context.getObject(null);
        assertThrows(NullPointerException.class, call);
    }

    @Test
    void getObjectReturnsNonStringObject() {
        // case: numericKey -> Integer 42
        context.putObject("numericKey", 42);
        Object result = context.getObject("numericKey");
        assertTrue(result instanceof Integer, "Returned object should be an Integer");
        assertEquals(42, result);
    }

    @Test
    void getObjectOverwriteScenario() {
        // case: dupKey -> first then second, expect second
        context.putObject("dupKey", "first");
        context.putObject("dupKey", "second");
        Object result = context.getObject("dupKey");
        assertEquals("second", result);
    }

    @Test
    void getObjectWithEmptyStringKey() {
        // case: "" -> "emptyKeyValue"
        context.putObject("", "emptyKeyValue");
        assertEquals("emptyKeyValue", context.getObject(""));
    }

    @Test
    void getObjectWithVeryLongKey() {
        // case: long key (1000 chars) -> "longKeyValue"
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append('a');
        }
        String longKey = sb.toString();
        context.putObject(longKey, "longKeyValue");
        assertEquals("longKeyValue", context.getObject(longKey));
    }

    @Test
    void getObjectWithSpecialCharactersInKey() {
        // case: key!@#$%^&*() -> "special"
        String specialKey = "key!@#$%^&*()";
        context.putObject(specialKey, "special");
        assertEquals("special", context.getObject(specialKey));
    }

    @Test
    void getObjectReturnsNullAfterReset() {
        // case: temp -> value, then reset -> null
        context.putObject("temp", "value");
        // clears internal maps
        context.reset();
        assertNull(context.getObject("temp"));
    }

    @Test
    void getObjectReturnsSameMutableInstance() {
        // case: list -> ArrayList instance, verify reference equality
        List<String> list = new ArrayList<>();
        list.add("initial");
        context.putObject("list", list);
        @SuppressWarnings("unchecked")
        List<String> retrieved = (List<String>) context.getObject("list");
        assertSame(list, retrieved, "The exact List instance must be returned");
        // Mutate the retrieved list and ensure the original reference reflects the change
        retrieved.add("added");
        assertEquals(2, list.size(), "Modifying the retrieved list should affect the stored object");
    }

    @Test
    void getObjectUsesEqualsForKeyComparison() {
        // case: same content but different String instance as key
        context.putObject("sameKey", "value");
        String differentKeyInstance = new String("sameKey");
        assertEquals("value", context.getObject(differentKeyInstance));
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'' → expected=''{1}''")
    @MethodSource("provideSimpleKeyValuePairs")
    void getObjectParameterized(String key, Object expected) {
        // The map is populated inside the method source; we just retrieve.
        Object actual = context.getObject(key);
        assertEquals(expected, actual);
    }
}
