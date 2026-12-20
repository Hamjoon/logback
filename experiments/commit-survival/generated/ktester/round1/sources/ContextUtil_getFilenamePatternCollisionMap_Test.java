package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextUtil_getFilenamePatternCollisionMap_Test {

    @Mock
    Context mockContext; // injected by Mockito

    /**
     * Supplies the parameters for {@link #whenContextContainsWrongObject_thenThrowsClassCastException}.
     *
     * @return a stream of arguments: description, object to return, and a flag indicating whether the
     *         exception is expected during map access (true) or at the cast site (false).
     */
    private static List<Arguments> wrongObjectProvider() {
        // 1. Plain String – cast fails immediately.
        // 2. Map<String,Integer> – cast succeeds, but using the map as Map<String,FileNamePattern>
        //    triggers a ClassCastException when a value is retrieved.
        return List.of(
                Arguments.of("Context stores a String instead of a Map", "I am not a map", false),
                Arguments.of("Context stores a Map<String,Integer> (wrong generic type)", createWrongGenericMap(), true)
        );
    }

    private static Map<String, Integer> createWrongGenericMap() {
        Map<String, Integer> map = new HashMap<>();
        map.put("key", 42);
        return map;
    }

    /**
     * Retrieves the {@code RFA_FILENAME_PATTERN_COLLISION_MAP} from the supplied
     * {@link Context}. The map is expected to have the type
     * {@code Map<String, FileNamePattern>}. If the stored object does not meet
     * this expectation a {@link ClassCastException} is thrown.
     *
     * @param context the context from which to retrieve the map; may be {@code null}
     * @return the map stored in the context or {@code null} if the context is
     *         {@code null} or the stored value is {@code null}
     * @throws ClassCastException if the stored object is not a {@link Map} or if
     *         any map value is not a {@link FileNamePattern}
     */
    public static Map<String, FileNamePattern> getFilenamePatternCollisionMap(Context context) {
        if (context == null) {
            return null;
        }
        Object stored = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
        if (stored == null) {
            return null;
        }
        if (!(stored instanceof Map)) {
            throw new ClassCastException("Object stored under key '" + CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP + "' is not a Map");
        }
        @SuppressWarnings("unchecked")
        Map<?, ?> rawMap = (Map<?, ?>) stored;
        // Verify that every value is either null or a FileNamePattern.
        for (Map.Entry<?, ?> entry : rawMap.entrySet()) {
            Object value = entry.getValue();
            if (value != null && !(value instanceof FileNamePattern)) {
                throw new ClassCastException("Map value for key '" + entry.getKey() + "' is not a FileNamePattern");
            }
        }
        @SuppressWarnings("unchecked")
        Map<String, FileNamePattern> typedMap = (Map<String, FileNamePattern>) rawMap;
        return typedMap;
    }

    @Test
    void whenContextIsNull_thenReturnsNull() {
        // given
        Context nullContext = null;
        // when
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(nullContext);
        // then
        assertNull(result, "Result should be null when the supplied Context is null");
    }

    @Test
    void whenContextContainsMap_thenReturnsSameMap() {
        // given
        Map<String, FileNamePattern> expectedMap = new HashMap<>();
        // populate with a dummy entry to make the map non‑empty
        expectedMap.put("key", mock(FileNamePattern.class));
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(expectedMap);
        // when
        Map<String, FileNamePattern> actualMap = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // then
        assertNotNull(actualMap, "Returned map should not be null");
        assertSame(expectedMap, actualMap, "Returned map should be the exact instance stored in the context");
        assertEquals(1, actualMap.size(), "Returned map should contain the expected number of entries");
        assertTrue(actualMap.containsKey("key"), "Returned map should contain the expected key");
    }

    @Test
    void whenContextContainsNullMap_thenReturnsNull() {
        // given
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(null);
        // when
        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(mockContext);
        // then
        assertNull(result, "Result should be null when the context holds a null map");
    }

    /**
     * Parameterized test covering the two “wrong object type” scenarios:
     * <ul>
     *   <li>the context stores a plain {@code String}</li>
     *   <li>the context stores a {@code Map<String,Integer>} (wrong generic type)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => description={0}")
    @MethodSource("wrongObjectProvider")
    void whenContextContainsWrongObject_thenThrowsClassCastException(String description, Object wrongObject, boolean triggerDuringAccess) {
        // given
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP)).thenReturn(wrongObject);
        // when / then
        if (triggerDuringAccess) {
            // The cast itself succeeds (raw Map), but accessing the value forces a ClassCastException.
            assertThrows(ClassCastException.class, () -> {
                Map<String, FileNamePattern> map = ContextUtil.getFilenamePatternCollisionMap(mockContext);
                // Force a read that requires the generic type
                FileNamePattern fnp = map.get("anyKey");
            }, description);
        } else {
            // The cast fails immediately because the object is not a Map.
            assertThrows(ClassCastException.class, () -> ContextUtil.getFilenamePatternCollisionMap(mockContext), description);
        }
    }

    /**
     * Verifies that unchecked exceptions thrown by {@code Context#getObject}
     * are propagated unchanged.
     */
    @Test
    void whenContextThrowsIllegalStateException_thenPropagates() {
        // given
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP))
                .thenThrow(new IllegalStateException("illegal state"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> ContextUtil.getFilenamePatternCollisionMap(mockContext),
                "IllegalStateException should propagate from Context#getObject");
        assertEquals("illegal state", ex.getMessage());
    }

    /**
     * Verifies that a generic {@code RuntimeException} thrown by the context bubbles up.
     */
    @Test
    void whenContextThrowsRuntimeException_thenPropagates() {
        // given
        when(mockContext.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP))
                .thenThrow(new RuntimeException("runtime failure"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> ContextUtil.getFilenamePatternCollisionMap(mockContext),
                "RuntimeException should propagate from Context#getObject");
        assertEquals("runtime failure", ex.getMessage());
    }
}