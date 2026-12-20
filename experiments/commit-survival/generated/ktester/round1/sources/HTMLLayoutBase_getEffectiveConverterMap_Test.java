package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getEffectiveConverterMap_Test {

    /**
     * Concrete implementation of the abstract HTMLLayoutBase used only for testing.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        private final Map<String, String> defaultMap;

        TestHTMLLayoutBase(Map<String, String> defaultMap) {
            this.defaultMap = defaultMap;
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return defaultMap;
        }

        /**
         * Minimal implementation required by {@link HTMLLayoutBase}.
         * The actual layout content is irrelevant for the tests that focus on
         * {@code getEffectiveConverterMap()}.
         */
        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    /**
     * Provides a stream of arguments for {@link #effectiveMapMergesCorrectly}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>defaultMap – may be {@code null} or empty</li>
     *   <li>contextMap – may be {@code null} or empty (or {@code null} object in context)</li>
     *   <li>expectedMap – the map that {@code getEffectiveConverterMap()} should return</li>
     * </ul>
     */
    private static Stream<Arguments> effectiveMapProvider() {
        // 1. both null → empty map
        Map<String, String> expectedEmpty = Collections.emptyMap();
        // 2. default non‑null, context null → default only
        Map<String, String> defaultOnly = mapOf("key1", "value1", "key2", "value2");
        // 3. default null, context non‑null → context only
        Map<String, String> contextOnly = mapOf("cKey", "cValue");
        // 4. default non‑null, context map null (object in context is null) → default only
        Map<String, String> defaultSingle = mapOf("dKey", "dValue");
        // 5. both non‑null with overlapping key → context overrides
        Map<String, String> defaultOverlap = mapOf("common", "defaultValue", "onlyDefault", "defaultOnly");
        Map<String, String> contextOverlap = mapOf("common", "contextValue", "onlyContext", "contextOnly");
        Map<String, String> expectedOverlap = mapOf("common", "contextValue", "onlyDefault", "defaultOnly", "onlyContext", "contextOnly");
        // 6. default empty map, context null → empty map
        Map<String, String> emptyDefault = Collections.emptyMap();
        return Stream.of(// both null
        Arguments.of(null, null, expectedEmpty), // default non‑null, context null
        Arguments.of(defaultOnly, null, defaultOnly), // default null, context non‑null
        Arguments.of(null, contextOnly, contextOnly), // default non‑null, context object null
        Arguments.of(defaultSingle, null, defaultSingle), // both non‑null with overlap
        Arguments.of(defaultOverlap, contextOverlap, expectedOverlap), // default empty, context null
        Arguments.of(emptyDefault, null, Collections.emptyMap()));
    }

    /**
     * Convenience method to build a {@code Map<String,String>} from an even number of arguments.
     *
     * @param entries alternating key and value strings
     * @return an immutable map containing the supplied entries
     */
    private static Map<String, String> mapOf(String... entries) {
        if (entries.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required (key/value pairs).");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            map.put(entries[i], entries[i + 1]);
        }
        return Collections.unmodifiableMap(map);
    }

    @Test
    void effectiveMapContainsBothDefaultAndContextEntries_andContextOverrides() {
        // ----- given ---------------------------------------------------------
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("a", "1");
        // will be overridden by context
        defaultMap.put("b", "2");
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("b", "override");
        contextMap.put("c", "3");
        Context mockContext = mock(Context.class);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(contextMap);
        TestHTMLLayoutBase layout = new TestHTMLLayoutBase(defaultMap);
        layout.setContext(mockContext);
        // ----- when ----------------------------------------------------------
        Map<String, String> effective = layout.getEffectiveConverterMap();
        // ----- then ----------------------------------------------------------
        assertNotNull(effective, "Effective map must not be null");
        assertEquals(3, effective.size(), "Effective map should contain three entries");
        assertEquals("1", effective.get("a"));
        assertEquals("override", effective.get("b"), "Context entry should override default");
        assertEquals("3", effective.get("c"));
    }

    @Test
    void effectiveMapWhenDefaultMapIsNullUsesOnlyContextMap() {
        // ----- given ---------------------------------------------------------
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("x", "42");
        Context mockContext = mock(Context.class);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(contextMap);
        // defaultMap is null for this instance
        TestHTMLLayoutBase layout = new TestHTMLLayoutBase(null);
        layout.setContext(mockContext);
        // ----- when ----------------------------------------------------------
        Map<String, String> effective = layout.getEffectiveConverterMap();
        // ----- then ----------------------------------------------------------
        assertNotNull(effective);
        assertEquals(1, effective.size());
        assertEquals("42", effective.get("x"));
    }

    @Test
    void effectiveMapWhenContextIsNullUsesOnlyDefaultMap() {
        // ----- given ---------------------------------------------------------
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("p", "alpha");
        TestHTMLLayoutBase layout = new TestHTMLLayoutBase(defaultMap);
        // No context is set (null)
        // ----- when ----------------------------------------------------------
        Map<String, String> effective = layout.getEffectiveConverterMap();
        // ----- then ----------------------------------------------------------
        assertNotNull(effective);
        assertEquals(1, effective.size());
        assertEquals("alpha", effective.get("p"));
    }

    /**
     * Verifies that {@code getEffectiveConverterMap()} correctly merges the default
     * converter map with the map stored in the {@link Context}.
     *
     * <p>The test is parameterised to cover all normal combinations of
     * default and context maps, including {@code null} and empty maps.</p>
     */
    @ParameterizedTest(name = "[{index}] default={0}, context={1}")
    @MethodSource("effectiveMapProvider")
    void effectiveMapMergesCorrectly(Map<String, String> defaultMap, Map<String, String> contextMap, Map<String, String> expected) {
        // ----- given ---------------------------------------------------------
        Context mockContext = mock(Context.class);
        // When contextMap is null we let the mock return null; otherwise return the map.
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(contextMap);
        TestHTMLLayoutBase layout = new TestHTMLLayoutBase(defaultMap);
        layout.setContext(mockContext);
        // ----- when ----------------------------------------------------------
        Map<String, String> effective = layout.getEffectiveConverterMap();
        // ----- then ----------------------------------------------------------
        assertNotNull(effective, "Effective map must never be null");
        assertEquals(expected.size(), effective.size(), "Effective map size should match expected size");
        assertEquals(expected, effective, "Effective map content does not match expected");
    }

    @Test
    void effectiveMapThrowsWhenContextObjectIsNotAMap() {
        // ----- given ---------------------------------------------------------
        Context mockContext = mock(Context.class);
        // Return a String instead of a Map – this will cause a ClassCastException
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn("I am not a map");
        TestHTMLLayoutBase layout = new TestHTMLLayoutBase(null);
        layout.setContext(mockContext);
        // ----- when / then --------------------------------------------------
        assertThrows(ClassCastException.class, layout::getEffectiveConverterMap, "A ClassCastException should be thrown when the context object is not a Map");
    }

    @Test
    void effectiveMapThrowsWhenContextMapHasWrongGenericTypes() {
        // ----- given ---------------------------------------------------------
        // Create a raw map with Integer keys/values – it will be cast to Map<String,String>
        Map<Integer, Integer> wrongTypedMap = new HashMap<>();
        wrongTypedMap.put(1, 100);
        wrongTypedMap.put(2, 200);
        Context mockContext = mock(Context.class);
        // The raw map is returned; the cast succeeds but putAll will fail.
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(wrongTypedMap);
        TestHTMLLayoutBase layout = new TestHTMLLayoutBase(null);
        layout.setContext(mockContext);
        // ----- when / then --------------------------------------------------
        assertThrows(ClassCastException.class, layout::getEffectiveConverterMap, "A ClassCastException should be thrown when the context map contains non‑String keys/values");
    }
}
