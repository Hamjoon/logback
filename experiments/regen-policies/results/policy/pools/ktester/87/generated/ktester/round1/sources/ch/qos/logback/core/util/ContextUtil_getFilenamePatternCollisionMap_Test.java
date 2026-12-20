package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static ch.qos.logback.core.CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class ContextUtil_getFilenamePatternCollisionMap_Test {

    @Mock
    Context // injected by Mockito
    mockContext;

    @Test
    void whenContextIsNull_thenReturnsNull() {
        // Act
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(null);
        // Assert
        assertNull(result, "Expected null when the supplied Context is null");
    }

    @Test
    void whenContextHasNoCollisionMap_thenReturnsNull() {
        // Arrange: mock Context to return null for the specific key
        when(mockContext.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(null);
        // Act
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // Assert
        assertNull(result, "Expected null when the Context does not contain a collision map");
        verify(mockContext, times(1)).getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
    }

    @Test
    void whenContextContainsCollisionMap_thenReturnsSameMap() {
        // Arrange: create a sample map with dummy FileNamePattern entries
        FileNamePattern dummyPattern = mock(FileNamePattern.class);
        Map<String, FileNamePattern> expectedMap = new HashMap<>();
        expectedMap.put("key1", dummyPattern);
        expectedMap.put("key2", dummyPattern);
        when(mockContext.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(expectedMap);
        // Act
        Map<String, FileNamePattern> actualMap = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // Assert
        assertNotNull(actualMap, "The returned map should not be null");
        assertSame(expectedMap, actualMap, "The method should return the exact map stored in the Context");
        assertEquals(2, actualMap.size(), "The map should contain the expected number of entries");
        verify(mockContext, times(1)).getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
    }

    @Test
    void whenContextContainsEmptyMap_thenReturnsSameEmptyMap() {
        // Arrange: an empty map stored in the context
        Map<String, FileNamePattern> emptyMap = new HashMap<>();
        when(mockContext.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(emptyMap);
        // Act
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // Assert
        assertNotNull(result, "Result should not be null when an empty map is stored");
        assertSame(emptyMap, result, "The method must return the exact map instance from the Context");
        assertTrue(result.isEmpty(), "Returned map should be empty");
        verify(mockContext, times(1)).getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
    }

    @Test
    void whenContextContainsPopulatedMap_thenReturnsSameMap() {
        // Arrange: create a sample map with dummy FileNamePattern entries
        FileNamePattern dummyPattern = mock(FileNamePattern.class);
        Map<String, FileNamePattern> expectedMap = new HashMap<>();
        expectedMap.put("key1", dummyPattern);
        expectedMap.put("key2", dummyPattern);
        when(mockContext.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(expectedMap);
        // Act
        Map<String, FileNamePattern> actualMap = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // Assert
        assertNotNull(actualMap, "The returned map should not be null");
        assertSame(expectedMap, actualMap, "The method should return the exact map stored in the Context");
        assertEquals(2, actualMap.size(), "The map should contain the expected number of entries");
        verify(mockContext, times(1)).getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
    }

    @Test
    void whenContextContainsWrongType_thenThrowsClassCastException() {
        // Arrange: Context returns a String instead of the expected Map
        when(mockContext.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn("I am not a map");
        // Act & Assert
        assertThrows(ClassCastException.class, () -> ContextUtil.getFilenamePatternCollisionMap(mockContext), "A ClassCastException should be thrown when the stored object is of the wrong type");
        verify(mockContext, times(1)).getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
    }

    @Test
    void whenMapContainsNullKey_thenReturnsMapPreservingNullKey() {
        // Arrange: map with a null key
        FileNamePattern dummyPattern = mock(FileNamePattern.class);
        Map<String, FileNamePattern> mapWithNullKey = new HashMap<>();
        mapWithNullKey.put(null, dummyPattern);
        when(mockContext.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(mapWithNullKey);
        // Act
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // Assert
        assertSame(mapWithNullKey, result, "Returned map instance must be the same as stored");
        assertTrue(result.containsKey(null), "Map should contain the null key");
        assertEquals(dummyPattern, result.get(null), "Value for null key should be preserved");
        verify(mockContext, times(1)).getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
    }

    @Test
    void whenMapContainsNullValue_thenReturnsMapPreservingNullValue() {
        // Arrange: map with a null value
        Map<String, FileNamePattern> mapWithNullValue = new HashMap<>();
        mapWithNullValue.put("someKey", null);
        when(mockContext.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(mapWithNullValue);
        // Act
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // Assert
        assertSame(mapWithNullValue, result, "Returned map instance must be the same as stored");
        assertTrue(result.containsKey("someKey"), "Map should contain the expected key");
        assertNull(result.get("someKey"), "Value for the key should be null");
        verify(mockContext, times(1)).getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
    }

    @Test
    void whenContextStoresUnmodifiableMap_thenReturnsSameInstance() {
        // Arrange: create an unmodifiable map
        FileNamePattern dummyPattern = mock(FileNamePattern.class);
        Map<String, FileNamePattern> modifiable = new HashMap<>();
        modifiable.put("k", dummyPattern);
        Map<String, FileNamePattern> unmodifiable = Collections.unmodifiableMap(modifiable);
        when(mockContext.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(unmodifiable);
        // Act
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // Assert
        assertSame(unmodifiable, result, "Method must return the exact unmodifiable map instance");
        assertThrows(UnsupportedOperationException.class, () -> result.put("newKey", dummyPattern), "Returned map should remain unmodifiable");
        verify(mockContext, times(1)).getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
    }

    @Test
    void whenContextStoresTreeMap_thenReturnsSameTreeMapInstance() {
        // Arrange: a TreeMap with a custom ordering (natural ordering of keys)
        FileNamePattern dummyPattern = mock(FileNamePattern.class);
        TreeMap<String, FileNamePattern> treeMap = new TreeMap<>();
        treeMap.put("b", dummyPattern);
        treeMap.put("a", dummyPattern);
        when(mockContext.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(treeMap);
        // Act
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // Assert
        assertSame(treeMap, result, "Method should return the exact TreeMap instance");
        assertTrue(result instanceof TreeMap, "Returned map should be a TreeMap");
        // Verify natural ordering is preserved
        Iterator<String> it = result.keySet().iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        verify(mockContext, times(1)).getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
    }

    @Test
    void whenContextGetObjectThrowsRuntimeException_thenPropagates() {
        // Arrange: make the mock throw a RuntimeException
        RuntimeException runtimeEx = new RuntimeException("boom");
        when(mockContext.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP)).thenThrow(runtimeEx);
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ContextUtil.getFilenamePatternCollisionMap(mockContext), "RuntimeException from Context#getObject should propagate");
        assertSame(runtimeEx, thrown, "The same exception instance should be propagated");
        verify(mockContext, times(1)).getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
    }
}
