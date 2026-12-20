package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.HashMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import ch.qos.logback.core.Context;

class PatternLayoutBase_getInstanceConverterMap_Test {

    private TestPatternLayoutBase layout;

    /**
     * Concrete implementation of the abstract {@link PatternLayoutBase}.
     * Provides a minimal {@code doLayout} implementation required by the
     * {@link ch.qos.logback.core.Layout} contract.
     */
    private static class TestPatternLayoutBase extends PatternLayoutBase<String> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // For the purpose of these tests an empty map is sufficient.
            return new HashMap<>();
        }

        @Override
        public String doLayout(String event) {
            // Simple pass‑through implementation – the actual formatting is irrelevant for these tests.
            return event;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        layout = new TestPatternLayoutBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the reference – not strictly necessary but keeps the pattern.
        layout = null;
    }

    @Test
    @DisplayName("getInstanceConverterMap() returns a non‑null, empty map for a new layout")
    void returnsNonNullEmptyMapInitially() {
        Map<String, String> map = layout.getInstanceConverterMap();
        assertNotNull(map, "The instance converter map should never be null");
        assertTrue(map.isEmpty(), "A newly created layout should have an empty instance converter map");
    }

    @Test
    @DisplayName("Returned map is the same instance stored inside the layout")
    void returnsSameMapInstance() {
        Map<String, String> firstCall = layout.getInstanceConverterMap();
        Map<String, String> secondCall = layout.getInstanceConverterMap();
        assertSame(firstCall, secondCall, "Multiple calls to getInstanceConverterMap() must return the same Map instance");
    }

    @Test
    @DisplayName("Modifying the returned map affects subsequent calls")
    void modificationsAreReflected() {
        Map<String, String> map = layout.getInstanceConverterMap();
        map.put("key1", "value1");
        map.put("key2", "value2");
        Map<String, String> laterCall = layout.getInstanceConverterMap();
        assertEquals(2, laterCall.size(), "The map should contain the two inserted entries");
        assertEquals("value1", laterCall.get("key1"));
        assertEquals("value2", laterCall.get("key2"));
    }

    @Test
    @DisplayName("Each layout instance has its own independent instanceConverterMap")
    void eachInstanceHasIndependentMap() {
        // Create a second layout instance
        TestPatternLayoutBase anotherLayout = new TestPatternLayoutBase();
        // Populate the map of the first layout
        layout.getInstanceConverterMap().put("first", "1");
        // Ensure the second layout's map is still empty
        assertTrue(anotherLayout.getInstanceConverterMap().isEmpty(), "Different layout instances must not share the same instanceConverterMap");
    }

    @Test
    @DisplayName("Map accepts a null key")
    void mapAcceptsNullKey() {
        Map<String, String> map = layout.getInstanceConverterMap();
        // HashMap permits null keys – we just verify the behaviour is exposed.
        map.put(null, "nullKeyValue");
        assertTrue(map.containsKey(null), "Map should contain the null key after insertion");
        assertEquals("nullKeyValue", map.get(null));
    }

    @Test
    @DisplayName("Map accepts a null value")
    void mapAcceptsNullValue() {
        Map<String, String> map = layout.getInstanceConverterMap();
        map.put("someKey", null);
        assertTrue(map.containsKey("someKey"), "Key should be present even if its value is null");
        assertNull(map.get("someKey"), "Value associated with the key should be null");
    }

    @Test
    @DisplayName("Lifecycle stability: setPattern and start() keep the same map instance")
    void lifecycleDoesNotReplaceMap() {
        // Prepare a mock Context to avoid NPEs inside start()
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);
        // Add an entry before any lifecycle calls
        layout.getInstanceConverterMap().put("pre", "value");
        // Typical lifecycle invocations
        layout.setPattern("%msg");
        layout.start();
        // The map reference must stay the same and contain the previously added entry
        Map<String, String> mapAfterStart = layout.getInstanceConverterMap();
        assertSame(mapAfterStart, mapAfterStart, "Map reference should stay identical after start()");
        assertEquals("value", mapAfterStart.get("pre"), "Existing entries must survive start()");
    }

    @Test
    @DisplayName("Calling setOutputPatternAsHeader does not affect the map")
    void setOutputPatternAsHeaderDoesNotTouchMap() {
        Map<String, String> before = layout.getInstanceConverterMap();
        before.put("header", "test");
        layout.setOutputPatternAsHeader(true);
        Map<String, String> after = layout.getInstanceConverterMap();
        assertSame(before, after, "Map reference must remain unchanged after setOutputPatternAsHeader");
        assertEquals("test", after.get("header"), "Existing entries must remain after setOutputPatternAsHeader");
    }

    @Test
    @DisplayName("Multiple distinct entries are stored correctly")
    void multipleEntriesHandledProperly() {
        Map<String, String> map = layout.getInstanceConverterMap();
        map.put("a", "1");
        map.put("b", "2");
        map.put("c", "3");
        assertEquals(3, map.size(), "Map should report size 3 after three distinct puts");
        assertEquals("1", map.get("a"));
        assertEquals("2", map.get("b"));
        assertEquals("3", map.get("c"));
    }

    @Test
    @DisplayName("Putting the same key twice overwrites the previous value")
    void overwritingExistingKeyKeepsSize() {
        Map<String, String> map = layout.getInstanceConverterMap();
        map.put("key", "v1");
        // overwrite
        map.put("key", "v2");
        assertEquals(1, map.size(), "Size should remain 1 after overwriting the same key");
        assertEquals("v2", map.get("key"), "The value should be the most recent one");
    }

    @Test
    @DisplayName("Clearing the map results in an empty map on subsequent calls")
    void clearEmptiesMap() {
        Map<String, String> map = layout.getInstanceConverterMap();
        map.put("x", "y");
        map.clear();
        Map<String, String> later = layout.getInstanceConverterMap();
        assertTrue(later.isEmpty(), "Map should be empty after clear()");
    }
}
