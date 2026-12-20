package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static ch.qos.logback.core.CoreConstants.FA_FILENAME_COLLISION_MAP;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ContextUtil_getFilenameCollisionMap_Test {

    @Mock
    private Context mockContext;

    private Map<String, String> collisionMap;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a fresh map for each test
        collisionMap = new HashMap<>();
        // Configure the mock to return the map when the specific key is requested
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenReturn(collisionMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions and clear the map to avoid cross‑test contamination.
        reset(mockContext);
        collisionMap.clear();
    }

    /**
     * Supplies a stream of map instances together with a short description.
     * Each map is pre‑populated according to the scenario.
     */
    private static Stream<Arguments> validMapProvider() {
        // 1. Empty HashMap (default from @BeforeEach)
        Map<String, String> emptyMap = new HashMap<>();
        // 2. Populated HashMap
        Map<String, String> populatedMap = new HashMap<>();
        populatedMap.put("key1", "value1");
        populatedMap.put("key2", "value2");
        // 3. Map with a null key
        Map<String, String> nullKeyMap = new HashMap<>();
        nullKeyMap.put(null, "nullKeyValue");
        // 4. Map with a null value
        Map<String, String> nullValueMap = new HashMap<>();
        nullValueMap.put("someKey", null);
        // 5. Unmodifiable map
        Map<String, String> unmodifiableMap = Collections.unmodifiableMap(populatedMap);
        // 6. TreeMap (ordered map)
        Map<String, String> treeMap = new TreeMap<>();
        treeMap.put("a", "1");
        treeMap.put("b", "2");
        // 7. Raw map with non‑String types (type erasure makes the cast succeed)
        @SuppressWarnings("unchecked")
        Map rawMap = new HashMap<>();
        rawMap.put(1, 100);
        rawMap.put(2, 200);
        return Stream.of(Arguments.of(emptyMap, "empty HashMap"), Arguments.of(populatedMap, "populated HashMap"), Arguments.of(nullKeyMap, "map with null key"), Arguments.of(nullValueMap, "map with null value"), Arguments.of(unmodifiableMap, "unmodifiable map"), Arguments.of(treeMap, "TreeMap instance"), Arguments.of(rawMap, "raw map with non‑String entries"));
    }

    @Test
    void whenContextIsNull_thenReturnsNull() {
        // given
        Context nullContext = null;
        // when
        Map<String, String> result = ContextUtil.getFilenameCollisionMap(nullContext);
        // then
        assertNull(result, "Expected null when context is null");
    }

    @Test
    void whenContextHasNoCollisionMap_thenReturnsNullFromContext() {
        // given
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenReturn(null);
        // when
        Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
        // then
        assertNull(result, "Expected null when context does not contain the collision map");
    }

    @Test
    void whenContextContainsCollisionMap_thenReturnsSameMapInstance() {
        // given
        collisionMap.put("file1.log", "file1-1.log");
        collisionMap.put("file2.log", "file2-1.log");
        // when
        Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
        // then
        assertNotNull(result, "Result should not be null when map is present");
        assertSame(collisionMap, result, "Result should be the exact map stored in the context");
        assertEquals(2, result.size(), "Map should contain the expected number of entries");
        assertEquals("file1-1.log", result.get("file1.log"));
        assertEquals("file2-1.log", result.get("file2.log"));
    }

    @Test
    void whenContextReturnsDifferentObjectType_thenClassCastExceptionIsThrown() {
        // given
        // Simulate a wrong type stored under the key
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenReturn("not a map");
        // when / then
        assertThrows(ClassCastException.class, () -> {
            ContextUtil.getFilenameCollisionMap(mockContext);
        }, "Expected ClassCastException when the stored object is not a Map<String,String>");
    }

    @ParameterizedTest(name = "when context returns {1} then the same map instance is returned")
    @MethodSource("validMapProvider")
    void whenContextContainsValidMap_thenReturnsSameInstance(Map<String, String> suppliedMap, String description) {
        // given – re‑configure the mock to return the supplied map
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenReturn(suppliedMap);
        // when
        Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
        // then – the method must return the exact same reference
        assertSame(suppliedMap, result, "The returned map should be the exact instance stored in the context");
        // Additional sanity checks for content (especially for the populated cases)
        assertEquals(suppliedMap.size(), result.size(), "Returned map should contain the same number of entries");
        assertTrue(result.entrySet().containsAll(suppliedMap.entrySet()), "Returned map should contain all entries of the supplied map");
    }

    @Test
    void whenContextReturnsList_thenClassCastExceptionIsThrown() {
        // given
        List<String> wrongType = Arrays.asList("a", "b");
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenReturn(wrongType);
        // when / then
        assertThrows(ClassCastException.class, () -> ContextUtil.getFilenameCollisionMap(mockContext), "Expected ClassCastException when the stored object is a List");
    }

    @Test
    void whenContextGetObjectThrowsIllegalStateException_thenPropagates() {
        // given
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenThrow(new IllegalStateException("illegal state"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ContextUtil.getFilenameCollisionMap(mockContext));
        assertEquals("illegal state", ex.getMessage());
    }

    @Test
    void whenContextGetObjectThrowsNullPointerException_thenPropagates() {
        // given
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenThrow(new NullPointerException("null pointer"));
        // when / then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ContextUtil.getFilenameCollisionMap(mockContext));
        assertEquals("null pointer", ex.getMessage());
    }

    @Test
    void whenContextGetObjectThrowsSecurityException_thenPropagates() {
        // given
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenThrow(new SecurityException("security breach"));
        // when / then
        SecurityException ex = assertThrows(SecurityException.class, () -> ContextUtil.getFilenameCollisionMap(mockContext));
        assertEquals("security breach", ex.getMessage());
    }
}