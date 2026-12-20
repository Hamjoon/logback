package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class PatternLayoutBase_getInstanceConverterMap_Test {

    private TestPatternLayoutBase layout;

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase}.
     * Only the abstract methods required for instantiation are overridden.
     */
    private static class TestPatternLayoutBase extends PatternLayoutBase<String> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public String getPattern() {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        protected String getPresentationHeaderPrefix() {
            return "";
        }

        @Override
        protected void setContextForConverters(Converter<String> head) {
            // No‑op for the test
        }

        /**
         * The only abstract method from {@link LayoutBase} that must be
         * implemented. For the purpose of these tests the layout simply
         * returns an empty string.
         */
        @Override
        public String doLayout(String event) {
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestPatternLayoutBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        layout = null;
    }

    /**
     * Supplies key/value pairs for the insertion tests.
     *
     * <p>Cases:
     * <ul>
     *   <li>Regular non‑null key/value</li>
     *   <li>Null key with non‑null value</li>
     *   <li>Non‑null key with null value</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> insertionProvider() {
        return Stream.of(Arguments.of("user", "%msg", "Map should contain the entry {user=%msg}"), Arguments.of(null, "%nullKey", "Map should contain a null key mapping to \"%nullKey\""), Arguments.of("nullValue", null, "Map should contain the entry {nullValue=null}"));
    }

    @Test
    void instanceConverterMap_isInitiallyEmpty() {
        // Verify that a freshly constructed layout returns a non‑null, empty map.
        Map<String, String> map = layout.getInstanceConverterMap();
        assertNotNull(map, "The instanceConverterMap should never be null");
        assertTrue(map.isEmpty(), "The instanceConverterMap should be empty after construction");
    }

    @Test
    void instanceConverterMap_returnsSameInstanceOnRepeatedCalls() {
        // Ensure the getter does not create a defensive copy.
        Map<String, String> firstCall = layout.getInstanceConverterMap();
        Map<String, String> secondCall = layout.getInstanceConverterMap();
        assertSame(firstCall, secondCall, "Repeated calls should return the same map instance");
    }

    @Test
    void instanceConverterMap_isMutable_andReflectedInSubsequentCalls() {
        // Demonstrate that the returned map is the live internal map.
        Map<String, String> map = layout.getInstanceConverterMap();
        map.put("key", "value");
        Map<String, String> laterMap = layout.getInstanceConverterMap();
        assertEquals(1, laterMap.size(), "Map should contain the entry added through the returned reference");
        assertEquals("value", laterMap.get("key"), "Stored value should match the one inserted");
    }

    @Test
    void instanceConverterMap_canBeReplacedByClearingAndAddingNewEntries() {
        // Populate the map
        layout.getInstanceConverterMap().put("a", "1");
        layout.getInstanceConverterMap().put("b", "2");
        assertEquals(2, layout.getInstanceConverterMap().size());
        // Clear and add a new entry
        layout.getInstanceConverterMap().clear();
        layout.getInstanceConverterMap().put("c", "3");
        Map<String, String> map = layout.getInstanceConverterMap();
        assertEquals(1, map.size());
        assertTrue(map.containsKey("c"));
        assertEquals("3", map.get("c"));
    }

    @Test
    void instanceConverterMap_canBeCleared_andReused() {
        // Populate, clear, then add a new entry – all operations affect the same internal map.
        layout.getInstanceConverterMap().put("a", "1");
        layout.getInstanceConverterMap().put("b", "2");
        assertEquals(2, layout.getInstanceConverterMap().size(), "Map should contain two entries before clearing");
        layout.getInstanceConverterMap().clear();
        assertTrue(layout.getInstanceConverterMap().isEmpty(), "Map should be empty after clear()");
        layout.getInstanceConverterMap().put("c", "3");
        Map<String, String> map = layout.getInstanceConverterMap();
        assertEquals(1, map.size(), "Map should contain exactly one entry after re‑adding");
        assertEquals("3", map.get("c"));
    }

    @ParameterizedTest(name = "[{index}] key={0}, value={1}")
    @MethodSource("insertionProvider")
    void instanceConverterMap_allowsInsertion(String key, String value, String assertionMessage) {
        // Insert the provided key/value pair into the live map.
        Map<String, String> map = layout.getInstanceConverterMap();
        map.put(key, value);
        // Retrieve the map again to ensure the insertion persisted.
        Map<String, String> laterMap = layout.getInstanceConverterMap();
        assertTrue(laterMap.containsKey(key), assertionMessage);
        assertEquals(value, laterMap.get(key), assertionMessage);
    }

    @Test
    void instanceConverterMap_isNotDefensivelyCopied() {
        // The same reference must be returned on each call – a defensive copy would break this.
        Map<String, String> first = layout.getInstanceConverterMap();
        first.put("x", "y");
        Map<String, String> second = layout.getInstanceConverterMap();
        assertSame(first, second, "The getter must return the exact internal map, not a copy");
        assertEquals("y", second.get("x"), "Changes via the first reference must be visible via the second");
    }
}
