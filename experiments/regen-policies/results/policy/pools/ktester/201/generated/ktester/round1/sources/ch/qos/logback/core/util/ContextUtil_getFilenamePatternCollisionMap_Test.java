package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextUtil_getFilenamePatternCollisionMap_Test {

    @Mock
    Context // injected by MockitoExtension
    mockContext;

    private static Stream<Arguments> invalidObjectProvider() {
        return Stream.of(Arguments.of("String object", "not a map"), Arguments.of("Integer object", Integer.valueOf(42)), Arguments.of("ArrayList<String>", new ArrayList<String>()), Arguments.of("Map<Integer,String>", Collections.singletonMap(1, "value")));
    }

    private static Stream<Arguments> runtimeExceptionProvider() {
        return Stream.of(Arguments.of("IllegalStateException", new IllegalStateException("boom")), Arguments.of("NullPointerException", new NullPointerException("null pointer")), Arguments.of("SecurityException", new SecurityException("access denied")), Arguments.of("Generic RuntimeException", new RuntimeException("unexpected")));
    }

    private static Stream<Arguments> differentMapImplementationProvider() {
        FileNamePattern dummy = mock(FileNamePattern.class);
        Map<String, FileNamePattern> linked = new LinkedHashMap<>();
        linked.put("k", dummy);
        Map<String, FileNamePattern> tree = new TreeMap<>();
        tree.put("k", dummy);
        Map<String, FileNamePattern> concurrent = new ConcurrentHashMap<>();
        concurrent.put("k", dummy);
        return Stream.of(Arguments.of("LinkedHashMap with single entry", linked), Arguments.of("TreeMap with single entry", tree), Arguments.of("ConcurrentHashMap with single entry", concurrent));
    }

    @Test
    void whenContextIsNull_thenReturnsNull() {
        // GIVEN: a null Context reference
        Context nullContext = null;
        // WHEN: the method under test is invoked
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(nullContext);
        // THEN: the result must be null
        assertNull(result, "Expected null when the supplied Context is null");
    }

    @Test
    void whenContextHasNoMap_thenReturnsNull() {
        // GIVEN: a Context that returns null for the collision‑map key
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(null);
        // WHEN
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // THEN
        assertNull(result, "Expected null when the Context does not contain a map for the key");
        // Verify that getObject was called exactly once with the correct key
        verify(mockContext, times(1)).getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
    }

    @Test
    void whenContextContainsMap_thenReturnsSameInstance() {
        // GIVEN: a map populated with dummy FileNamePattern instances
        FileNamePattern dummyPattern1 = mock(FileNamePattern.class);
        FileNamePattern dummyPattern2 = mock(FileNamePattern.class);
        Map<String, FileNamePattern> expectedMap = new HashMap<>();
        expectedMap.put("pattern1", dummyPattern1);
        expectedMap.put("pattern2", dummyPattern2);
        // The Context mock returns this map when queried with the correct key
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(expectedMap);
        // WHEN
        Map<String, FileNamePattern> actualMap = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // THEN
        assertNotNull(actualMap, "The returned map should not be null");
        assertSame(expectedMap, actualMap, "The method must return the exact map instance stored in the Context");
        assertEquals(2, actualMap.size(), "Map size should match the injected map");
        assertTrue(actualMap.containsKey("pattern1"));
        assertTrue(actualMap.containsKey("pattern2"));
        // Verify interaction with the mock
        verify(mockContext, times(1)).getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
    }

    @Test
    void whenContextContainsEmptyMap_thenReturnsSameInstance() {
        // GIVEN: an empty map stored in the Context
        Map<String, FileNamePattern> emptyMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(emptyMap);
        // WHEN
        Map<String, FileNamePattern> actual = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // THEN
        assertNotNull(actual, "Returned map must not be null");
        assertSame(emptyMap, actual, "Method must return the exact empty map instance");
        assertTrue(actual.isEmpty(), "Returned map should be empty");
        verify(mockContext, times(1)).getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
    }

    @Test
    void whenMapContainsNullKey_thenReturnedMapPreservesNullKey() {
        // GIVEN
        FileNamePattern pattern = mock(FileNamePattern.class);
        Map<String, FileNamePattern> map = new HashMap<>();
        // null key
        map.put(null, pattern);
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(map);
        // WHEN
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // THEN
        assertSame(map, result, "Returned map instance must be unchanged");
        assertTrue(result.containsKey(null), "Map must contain the null key");
        assertEquals(pattern, result.get(null));
    }

    @Test
    void whenMapContainsNullValue_thenReturnedMapPreservesNullValue() {
        // GIVEN
        Map<String, FileNamePattern> map = new HashMap<>();
        // null value
        map.put("key1", null);
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(map);
        // WHEN
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // THEN
        assertSame(map, result);
        assertTrue(result.containsKey("key1"));
        assertNull(result.get("key1"), "Value for 'key1' must be null");
    }

    @Test
    void whenMapContainsNullKeyAndNullValue_thenReturnedMapPreservesBoth() {
        // GIVEN
        Map<String, FileNamePattern> map = new HashMap<>();
        map.put(null, null);
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(map);
        // WHEN
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // THEN
        assertSame(map, result);
        assertTrue(result.containsKey(null));
        assertNull(result.get(null));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidObjectProvider")
    void whenContextReturnsInvalidObject_thenClassCastException(String description, Object invalidObject) {
        // GIVEN
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(invalidObject);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ContextUtil.getFilenamePatternCollisionMap(mockContext), "Expected ClassCastException for: " + description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("runtimeExceptionProvider")
    void whenContextGetObjectThrows_thenExceptionPropagates(String description, RuntimeException exception) {
        // GIVEN
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP)).thenThrow(exception);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(exception.getClass(), () -> ContextUtil.getFilenamePatternCollisionMap(mockContext), "Expected exception to propagate: " + description);
        assertEquals(exception.getMessage(), thrown.getMessage(), "Exception message should be preserved");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("differentMapImplementationProvider")
    void whenContextProvidesDifferentMapImplementations_thenSameInstanceReturned(String description, Map<String, FileNamePattern> mapInstance) {
        // GIVEN
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(mapInstance);
        // WHEN
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // THEN
        assertSame(mapInstance, result, "Method should return the exact map instance for: " + description);
    }

    @Test
    void whenContextReturnsLargeMap_thenSameInstanceAndAllEntriesPresent() {
        // GIVEN: a map with 1,000 distinct entries
        Map<String, FileNamePattern> largeMap = new HashMap<>(1000);
        for (int i = 0; i < 1000; i++) {
            FileNamePattern pattern = mock(FileNamePattern.class);
            largeMap.put("key" + i, pattern);
        }
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(largeMap);
        // WHEN
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // THEN
        assertSame(largeMap, result, "Method must return the exact large map instance");
        assertEquals(1000, result.size(), "All 1,000 entries must be present");
        // Spot‑check a few entries to ensure they are the same objects
        assertSame(largeMap.get("key0"), result.get("key0"));
        assertSame(largeMap.get("key500"), result.get("key500"));
        assertSame(largeMap.get("key999"), result.get("key999"));
    }
}
