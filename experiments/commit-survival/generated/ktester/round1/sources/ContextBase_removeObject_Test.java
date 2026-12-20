package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextBase_removeObject_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase's constructor populates a few default entries (e.g. status manager,
        // logger context, etc.). For the purpose of these unit‑tests we want a clean
        // map, therefore we reset the context immediately after construction.
        context = new ContextBase();
        // <-- ensure the internal objectMap starts empty
        context.reset();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference; helps GC in larger test suites.
        context = null;
    }

    /**
     * Helper that returns the current size of the internal {@code objectMap}
     * via reflection. This method is package‑private in the production code,
     * so reflection is the only safe way to verify the map size without
     * breaking encapsulation.
     */
    private int getObjectMapSize() {
        try {
            Field field = ContextBase.class.getDeclaredField("objectMap");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            ConcurrentHashMap<String, Object> map = (ConcurrentHashMap<String, Object>) field.get(context);
            return map.size();
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access objectMap via reflection", e);
        }
    }

    /**
     * Supplies arguments for {@link #removeEmptyStringKey(boolean)}.
     *
     * @return a stream of {@link Arguments} where the first argument indicates
     *         whether the empty‑string key is pre‑populated.
     */
    private static Stream<Arguments> emptyStringKeyProvider() {
        return Stream.of(// entry exists and should be removed
        Arguments.of(true), // entry does not exist; operation is a no‑op
        Arguments.of(false));
    }

    @Test
    void removeExistingObject() {
        // given
        String key = "testKey";
        String value = "testValue";
        context.putObject(key, value);
        assertEquals(value, context.getObject(key), "precondition: object must be present");
        int sizeBefore = getObjectMapSize();
        assertEquals(1, sizeBefore, "precondition: map should contain exactly one entry");
        // when
        context.removeObject(key);
        // then
        assertNull(context.getObject(key), "object should have been removed");
        assertEquals(sizeBefore - 1, getObjectMapSize(), "map size must decrease by one after successful removal");
    }

    @Test
    void removeNonExistingObjectDoesNotThrow() {
        // given
        String existingKey = "existing";
        String existingValue = "value";
        context.putObject(existingKey, existingValue);
        int sizeBefore = getObjectMapSize();
        String nonExistingKey = "missingKey";
        // when / then
        assertDoesNotThrow(() -> context.removeObject(nonExistingKey), "removing a key that does not exist must not throw");
        assertEquals(existingValue, context.getObject(existingKey), "removing a different key must not affect existing entries");
        assertEquals(sizeBefore, getObjectMapSize(), "map size must remain unchanged when removing a non‑existent key");
    }

    @Test
    void removeOneOfMultipleObjectsLeavesOthersIntact() {
        // given
        String key1 = "key1";
        String key2 = "key2";
        String val1 = "val1";
        String val2 = "val2";
        context.putObject(key1, val1);
        context.putObject(key2, val2);
        int sizeBefore = getObjectMapSize();
        assertEquals(2, sizeBefore, "precondition: map should contain two entries");
        // when
        context.removeObject(key1);
        // then
        assertNull(context.getObject(key1), "first key should be removed");
        assertEquals(val2, context.getObject(key2), "second key must remain untouched");
        assertEquals(sizeBefore - 1, getObjectMapSize(), "map size must decrease by one after removing a single entry");
    }

    @Test
    void removeNullKeyThrowsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> context.removeObject(null), "Removing a null key should propagate NullPointerException from ConcurrentHashMap");
    }

    /**
     * Parameterized test for the empty‑string key scenario.
     *
     * <p>Two sub‑cases are exercised:</p>
     * <ul>
     *   <li>When an entry with an empty string key exists – it must be removed.</li>
     *   <li>When no such entry exists – the operation must be a no‑op.</li>
     * </ul>
     *
     * @param prepopulate whether to put an entry with the empty string key before removal
     */
    @ParameterizedTest(name = "removeEmptyStringKey_prepopulate={0}")
    @MethodSource("emptyStringKeyProvider")
    void removeEmptyStringKey(boolean prepopulate) {
        String emptyKey = "";
        String value = "emptyValue";
        if (prepopulate) {
            context.putObject(emptyKey, value);
            assertEquals(value, context.getObject(emptyKey), "precondition: empty key must be present");
        }
        int sizeBefore = getObjectMapSize();
        // when
        assertDoesNotThrow(() -> context.removeObject(emptyKey), "Removing an empty string key must never throw");
        // then
        assertNull(context.getObject(emptyKey), "After removal, getObject should return null for empty key");
        int expectedSize = prepopulate ? sizeBefore - 1 : sizeBefore;
        assertEquals(expectedSize, getObjectMapSize(), "Map size should reflect whether an entry was actually removed");
    }
}
