package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.HashMap;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_getInstanceConverterMap_Test {

    private TestPatternLayout layout;

    /**
     * Concrete subclass used for testing the abstract {@link PatternLayoutBase}.
     * The {@code getDefaultConverterMap()} method must return a {@code Map<String,String>}
     * as defined by {@link PatternLayoutBase}. For the purpose of these tests the
     * default map can be empty.
     */
//     private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // Return an empty map – the tests only care about the instance map.
            return new HashMap<>();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        layout = new TestPatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        layout = null;
    }

    @Test
    void getInstanceConverterMap_returnsNonNullMap() {
        // GIVEN a freshly created PatternLayoutBase instance
        // WHEN we retrieve the instance converter map
        Map<String, Supplier<DynamicConverter>> map = layout.getInstanceConverterMap();
        // THEN the map should be non‑null and initially empty
        assertNotNull(map, "The instance converter map should never be null");
        assertTrue(map.isEmpty(), "The map should be empty for a newly constructed layout");
    }

    @Test
    void getInstanceConverterMap_returnsSameMutableMap() {
        // GIVEN a map retrieved from the layout
        Map<String, Supplier<DynamicConverter>> map = layout.getInstanceConverterMap();
        // AND a dummy supplier to store in the map
        Supplier<DynamicConverter> dummySupplier = () -> null;
        // WHEN we put a new entry into the retrieved map
        map.put("dummyKey", dummySupplier);
        // THEN the layout's internal map should reflect the change
        Map<String, Supplier<DynamicConverter>> internalMap = layout.getInstanceConverterMap();
        assertSame(map, internalMap, "The returned map should be the exact internal instance");
        assertEquals(1, internalMap.size(), "The internal map should contain the newly added entry");
        assertTrue(internalMap.containsKey("dummyKey"));
        assertEquals(dummySupplier, internalMap.get("dummyKey"));
    }

    @Test
    @DisplayName("getInstanceConverterMap returns a non‑null, empty map")
    void getInstanceConverterMap_returnsNonNullEmptyMap() {
        // GIVEN a freshly created PatternLayoutBase instance
        // WHEN we retrieve the instance converter map
        Map<String, Supplier<DynamicConverter>> map = layout.getInstanceConverterMap();
        // THEN the map should be non‑null and initially empty
        assertNotNull(map, "The instance converter map should never be null");
        assertTrue(map.isEmpty(), "The map should be empty for a newly constructed layout");
    }

    @Test
    @DisplayName("Returned map is mutable and reflects added entries")
    void getInstanceConverterMap_isMutable() {
        // GIVEN a map retrieved from the layout
        Map<String, Supplier<DynamicConverter>> map = layout.getInstanceConverterMap();
        // AND a dummy supplier to store in the map
        Supplier<DynamicConverter> dummySupplier = () -> null;
        // WHEN we put a new entry into the retrieved map
        map.put("dummyKey", dummySupplier);
        // THEN the layout's internal map should reflect the change
        Map<String, Supplier<DynamicConverter>> internalMap = layout.getInstanceConverterMap();
        assertSame(map, internalMap, "The returned map should be the exact internal instance");
        assertEquals(1, internalMap.size(), "The internal map should contain the newly added entry");
        assertTrue(internalMap.containsKey("dummyKey"));
        assertEquals(dummySupplier, internalMap.get("dummyKey"));
    }

    @Test
    @DisplayName("Same map instance is returned on successive calls")
    void getInstanceConverterMap_sameReferenceAcrossCalls() {
        // GIVEN two successive calls to getInstanceConverterMap()
        Map<String, Supplier<DynamicConverter>> firstCall = layout.getInstanceConverterMap();
        Map<String, Supplier<DynamicConverter>> secondCall = layout.getInstanceConverterMap();
        // THEN both references must be identical (==)
        assertSame(firstCall, secondCall, "Multiple calls must return the exact same Map instance");
        // AND modifications via the first reference must be visible via the second
        Supplier<DynamicConverter> testSupplier = () -> null;
        firstCall.put("testKey", testSupplier);
        assertEquals(1, secondCall.size(), "Changes made through one reference must be reflected in the other");
        assertTrue(secondCall.containsKey("testKey"));
        assertEquals(testSupplier, secondCall.get("testKey"));
    }
}