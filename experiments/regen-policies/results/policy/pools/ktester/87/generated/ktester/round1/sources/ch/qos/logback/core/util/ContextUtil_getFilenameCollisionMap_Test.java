import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContextUtil_getFilenameCollisionMap_Test {

    // mocked Context used in the tests
    @Mock
    Context mockContext;

    // a simple map to be returned by the mock
    private Map<String, String> sampleMap;

    class MyMap extends HashMap<String, String> {

        MyMap() {
            put("c", "3");
        }
    }

    /**
     * Simple custom map implementation used in one of the tests.
     */
//     class MyMap extends HashMap<String, String> {

        MyMap() {
            put("c", "3");
        }
    }

//     class MyMap extends HashMap<String, String> {

        MyMap() {
            put("c", "3");
        }
    }

    // an example custom map implementation (used in one test)
    @BeforeEach
    void setupBeforeEach() {
        sampleMap = new HashMap<>();
        sampleMap.put("file1", "collision1");
        sampleMap.put("file2", "collision2");
    }

    @AfterEach
    void teardownAfterEach() {
        sampleMap = null;
    }

//     @Test
//     void shouldReturnNullWhenContextIsNull() {
//         Context nullContext = null;
//         Map<String, String> result = ContextUtil.getFilenameCollisionMap(nullContext);
//         assertNull(result, "Result should be null when the supplied Context is null");
//     }

//     @Test
//     void shouldReturnMapFromContextWhenPresent() {
//         when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(sampleMap);
//         Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
//         assertSame(sampleMap, result, "The map returned by getFilenameCollisionMap should be the same instance stored in the Context");
//     }

//     @Test
//     void shouldReturnNullWhenContextDoesNotContainMap() {
//         when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(null);
//         Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
//         assertNull(result, "Result should be null when the Context does not hold a collision map");
//     }

//     @Test
//     void shouldReturnEmptyMapWhenContextReturnsEmptyMap() {
//         Map<String, String> emptyMap = Collections.emptyMap();
//         when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(emptyMap);
//         Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
//         assertSame(emptyMap, result, "The empty map instance should be returned unchanged");
//         assertTrue(result.isEmpty(), "Returned map should indeed be empty");
//     }

//     @Test
//     void shouldReturnPopulatedMapWhenContextReturnsPopulatedMap() {
//         Map<String, String> populated = new HashMap<>();
//         populated.put("a", "1");
//         populated.put("b", "2");
//         when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(populated);
//         Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
//         assertSame(populated, result, "The same populated map instance should be returned");
//         assertEquals(2, result.size());
//         assertEquals("1", result.get("a"));
//         assertEquals("2", result.get("b"));
//     }

//     @Test
//     void shouldThrowClassCastExceptionWhenContextReturnsWrongType() {
//         when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn("I am not a map");
//         assertThrows(ClassCastException.class, () -> ContextUtil.getFilenameCollisionMap(mockContext), "A ClassCastException should be thrown when the object is not a Map");
//     }

//     @Test
//     void shouldReturnMapContainingNullKeyAndValue() {
//         Map<String, String> mapWithNulls = new HashMap<>();
//         mapWithNulls.put(null, null);
//         when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(mapWithNulls);
//         Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
//         assertSame(mapWithNulls, result, "The same map instance containing null entry should be returned");
//         assertTrue(result.containsKey(null), "Map should contain a null key");
//         assertNull(result.get(null), "The value for the null key should be null");
//     }

//     @Test
//     void shouldReturnUnmodifiableMapUnchanged() {
//         Map<String, String> modifiable = new HashMap<>();
//         modifiable.put("x", "10");
//         modifiable.put("y", "20");
//         Map<String, String> unmodifiable = Collections.unmodifiableMap(modifiable);
//         when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(unmodifiable);
//         Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
//         assertSame(unmodifiable, result, "The unmodifiable map instance should be returned unchanged");
//         assertEquals(2, result.size());
//         assertEquals("10", result.get("x"));
//         assertEquals("20", result.get("y"));
//     }

//     @Test
//     void shouldReturnRawMapWhenContextProvidesRawMap() {
//         @SuppressWarnings("rawtypes")
//         Map rawMap = new HashMap();
//         rawMap.put("alpha", "A");
//         rawMap.put("beta", "B");
//         when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(rawMap);
//         Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
//         assertSame(rawMap, result, "The raw map instance should be returned unchanged");
//         assertEquals(2, result.size());
//         assertEquals("A", result.get("alpha"));
//         assertEquals("B", result.get("beta"));
//     }

//     @Test
//     void shouldPropagateRuntimeExceptionFromContext() {
//         when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenThrow(new RuntimeException("boom"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ContextUtil.getFilenameCollisionMap(mockContext), "RuntimeException from Context#getObject should propagate");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void shouldReturnCustomMapInstance() {
//         class MyMap extends HashMap<String, String> {
// 
//             MyMap() {
//                 put("c", "3");
//             }
//         }
//         MyMap customMap = new MyMap();
//         when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(customMap);
//         Map<String, String> result = ContextUtil.getFilenameCollisionMap(mockContext);
//         assertSame(customMap, result, "The custom map instance should be returned unchanged");
//         assertEquals(1, result.size());
//         assertEquals("3", result.get("c"));
//     }
}