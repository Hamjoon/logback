package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static ch.qos.logback.core.CoreConstants.FA_FILENAME_COLLISION_MAP;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ContextUtil_getFilenameCollisionMap_Test {

    /**
     * Mocked {@link Context} used in the tests.
     */
    @Mock
    Context mockContext;

    /**
     * A simple map used as a stubbed return value.
     */
    private Map<String, String> stubMap;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a fresh map for each test to avoid cross‑test contamination.
        stubMap = new HashMap<>();
        stubMap.put("file1.log", "file1-1.log");
        stubMap.put("file2.log", "file2-1.log");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to ensure a clean state for the next test.
        reset(mockContext);
    }

    /**
     * Supplies various map instances that the mock context will return.
     * Each entry contains:
     *   - a description (used only for readability)
     *   - the map object to be returned by the mock
     *   - a boolean indicating whether the test should also verify reference identity
     */
    private static Stream<Arguments> provideMapScenarios() {
        Map<String, String> simpleMap = new HashMap<>();
        simpleMap.put("file1", "path1");
        simpleMap.put("file2", "path2");
        Map<String, String> emptyMap = Collections.emptyMap();
        Map<String, String> mapWithNullValues = new HashMap<>();
        mapWithNullValues.put("key1", null);
        mapWithNullValues.put("key2", "value2");
        // Raw map with non‑String keys/values (type erasure makes the cast succeed)
        Map rawMap = new HashMap();
        rawMap.put(1, "one");
        rawMap.put("two", 2);
        Map<String, String> immutableMap = Collections.unmodifiableMap(simpleMap);
        Map<String, String> concurrentMap = new ConcurrentHashMap<>(simpleMap);
        return Stream.of(Arguments.of("Valid simple map", simpleMap, true), Arguments.of("Empty map", emptyMap, true), Arguments.of("Map with null values", mapWithNullValues, true), Arguments.of("Raw map with non‑String keys/values", rawMap, true), Arguments.of("Unmodifiable map", immutableMap, true), Arguments.of("ConcurrentHashMap", concurrentMap, true));
    }

    @Test
    void whenContextIsNull_thenReturnsNull() {
        // Act
        Map<String, String> result = ContextUtil.getFilenameCollisionMap(null);
        // Assert
        assertNull(result, "Expected null when the supplied Context is null");
    }

    @Test
    void whenContextDoesNotContainKey_thenReturnsNull() {
        // Arrange: the mock returns null for the specific key.
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenReturn(null);
        // Act
        Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
        // Assert
        assertNull(result, "Expected null when the context does not hold the collision map");
        verify(mockContext, times(1)).getObject(FA_FILENAME_COLLISION_MAP);
    }

    @Test
    void whenContextContainsValidMap_thenReturnsThatMap() {
        // Arrange: stub the context to return the prepared map.
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenReturn(stubMap);
        // Act
        Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
        // Assert
        assertNotNull(result, "Expected a non‑null map when the context holds a valid map");
        assertEquals(stubMap, result, "The returned map should be exactly the one stored in the context");
        verify(mockContext, times(1)).getObject(FA_FILENAME_COLLISION_MAP);
    }

    @Test
    void whenContextContainsWrongType_thenThrowsClassCastException() {
        // Arrange: return an object of an unexpected type.
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenReturn("not a map");
        // Act & Assert
        assertThrows(ClassCastException.class, () -> ContextUtil.getFilenameCollisionMap(mockContext), "A ClassCastException is expected when the stored object is not a Map<String,String>");
        verify(mockContext, times(1)).getObject(FA_FILENAME_COLLISION_MAP);
    }

    @Test
    void whenContextThrowsException_thenPropagatesIt() {
        // Arrange: make getObject throw an IllegalArgumentException.
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenThrow(new IllegalArgumentException("boom"));
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ContextUtil.getFilenameCollisionMap(mockContext), "The IllegalArgumentException should be propagated unchanged");
        assertEquals("boom", ex.getMessage());
        verify(mockContext, times(1)).getObject(FA_FILENAME_COLLISION_MAP);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideMapScenarios")
    void whenContextContainsMap_thenReturnsSameInstance(String description, Map<?, ?> mapReturnedByContext, boolean verifyIdentity) {
        // Arrange
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenReturn(mapReturnedByContext);
        // Act
        Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
        // Assert
        assertNotNull(result, "Result must not be null for " + description);
        assertEquals(mapReturnedByContext, result, "The returned map should be equal to the one stored in the context for " + description);
        if (verifyIdentity) {
            assertSame(mapReturnedByContext, result, "The method should return the exact same map instance for " + description);
        }
        verify(mockContext, times(1)).getObject(FA_FILENAME_COLLISION_MAP);
    }

    @Test
    void whenContextContainsMap_verifyGetObjectCalledExactlyOnce() {
        // Arrange
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenReturn(stubMap);
        // Act
        Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
        // Assert
        assertNotNull(result);
        verify(mockContext, times(1)).getObject(FA_FILENAME_COLLISION_MAP);
        // No further interactions should have happened.
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    void whenContextContainsMap_verifyReferenceIdentity() {
        // Arrange
        Map<String, String> storedMap = new HashMap<>();
        storedMap.put("x", "X");
        when(mockContext.getObject(FA_FILENAME_COLLISION_MAP)).thenReturn(storedMap);
        // Act
        Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
        // Assert
        assertSame(storedMap, result, "Returned map must be the exact same instance stored in the context");
    }
}
