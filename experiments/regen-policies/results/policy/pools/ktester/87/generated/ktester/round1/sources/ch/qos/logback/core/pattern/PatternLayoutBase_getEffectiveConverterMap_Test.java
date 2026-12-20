package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_getEffectiveConverterMap_Test {

    private TestPatternLayoutBase layout;

    @Mock
    private Context // mock of the Logback Context
    mockContext;

    /**
     * Concrete subclass used for testing the abstract {@link PatternLayoutBase}.
     */
    private static class TestPatternLayoutBase extends PatternLayoutBase<String> {

        private Map<String, String> defaultMap = new HashMap<>();

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return defaultMap;
        }

        void setDefaultMap(Map<String, String> map) {
            this.defaultMap = map;
        }

        // -----------------------------------------------------------------
        // The abstract {@code doLayout} method from {@link LayoutBase} must be
        // implemented. For the purpose of these tests the actual layout logic
        // is irrelevant, so we simply return an empty string.
        // -----------------------------------------------------------------
        @Override
        public String doLayout(String event) {
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestPatternLayoutBase();
        // Ensure the layout uses the mocked context for the duration of each test.
        layout.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear maps to avoid cross‑test contamination.
        layout.instanceConverterMap.clear();
        layout.setDefaultMap(new HashMap<>());
    }

    private static Stream<Arguments> provideEffectiveMapCases() {
        // 1. All three maps non‑null with overlapping keys.
        Map<String, String> default1 = new HashMap<>();
        default1.put("A", "defaultA");
        default1.put("B", "defaultB");
        default1.put("C", "defaultC");
        default1.put("D", "defaultD");
        Map<String, String> context1 = new HashMap<>();
        context1.put("B", "contextB");
        context1.put("D", "contextD");
        Map<String, String> instance1 = new HashMap<>();
        instance1.put("A", "instanceA");
        instance1.put("D", "instanceD");
        Map<String, String> expected1 = new HashMap<>();
        // instance wins
        expected1.put("A", "instanceA");
        // context wins over default
        expected1.put("B", "contextB");
        // only default
        expected1.put("C", "defaultC");
        // instance wins over context
        expected1.put("D", "instanceD");
        // 2. Default map is null, context and instance present.
        Map<String, String> default2 = null;
        Map<String, String> context2 = new HashMap<>();
        context2.put("X", "contextX");
        context2.put("Y", "contextY");
        Map<String, String> instance2 = new HashMap<>();
        // overrides context for X
        instance2.put("X", "instanceX");
        Map<String, String> expected2 = new HashMap<>();
        expected2.put("X", "instanceX");
        expected2.put("Y", "contextY");
        // 3. Context is null, default and instance present.
        Map<String, String> default3 = new HashMap<>();
        default3.put("M", "defaultM");
        default3.put("N", "defaultN");
        Map<String, String> context3 = null;
        Map<String, String> instance3 = new HashMap<>();
        // overrides default for M
        instance3.put("M", "instanceM");
        Map<String, String> expected3 = new HashMap<>();
        expected3.put("M", "instanceM");
        expected3.put("N", "defaultN");
        // 4. Context present but its registry object is null.
        Map<String, String> default4 = new HashMap<>();
        default4.put("P", "defaultP");
        default4.put("Q", "defaultQ");
        // registry object null
        Map<String, String> context4 = null;
        Map<String, String> instance4 = new HashMap<>();
        instance4.put("P", "instanceP");
        Map<String, String> expected4 = new HashMap<>();
        expected4.put("P", "instanceP");
        expected4.put("Q", "defaultQ");
        // 5. Instance map empty, default and context present with overlapping key "U".
        Map<String, String> default5 = new HashMap<>();
        default5.put("U", "defaultU");
        default5.put("V", "defaultV");
        Map<String, String> context5 = new HashMap<>();
        // overrides default
        context5.put("U", "contextU");
        // empty
        Map<String, String> instance5 = new HashMap<>();
        Map<String, String> expected5 = new HashMap<>();
        expected5.put("U", "contextU");
        expected5.put("V", "defaultV");
        // 6. All maps empty (default empty, context null, instance empty).
        Map<String, String> default6 = new HashMap<>();
        Map<String, String> context6 = null;
        Map<String, String> instance6 = new HashMap<>();
        Map<String, String> expected6 = new HashMap<>();
        // 7. Default null, context null, instance empty.
        Map<String, String> default7 = null;
        Map<String, String> context7 = null;
        Map<String, String> instance7 = new HashMap<>();
        Map<String, String> expected7 = new HashMap<>();
        return Stream.of(arguments("All three maps non‑null with overlapping keys", default1, context1, instance1, expected1), arguments("Default null, context and instance present", default2, context2, instance2, expected2), arguments("Context null, default and instance present", default3, context3, instance3, expected3), arguments("Context present but registry object null", default4, context4, instance4, expected4), arguments("Instance map empty, default and context overlap", default5, context5, instance5, expected5), arguments("All maps empty", default6, context6, instance6, expected6), arguments("Default null, context null, instance empty", default7, context7, instance7, expected7));
    }

    /**
     * When no maps are supplied (default, context and instance are all {@code null} or empty),
     * the resulting map should be empty.
     */
    @Test
    void getEffectiveConverterMap_whenAllMapsEmpty_returnsEmptyMap() {
        // default map is null by default (getDefaultConverterMap returns null)
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(null);
        Map<String, String> result = layout.getEffectiveConverterMap();
        assertTrue(result.isEmpty(), "Effective map should be empty when no source maps are present");
    }

    /**
     * Verify that the default map is included when the context and instance maps are absent.
     */
    @Test
    void getEffectiveConverterMap_withOnlyDefaultMap_returnsDefaultMap() {
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("d1", "default1");
        defaultMap.put("common", "defaultCommon");
        layout.setDefaultMap(defaultMap);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(null);
        Map<String, String> result = layout.getEffectiveConverterMap();
        assertEquals(2, result.size());
        assertEquals("default1", result.get("d1"));
        assertEquals("defaultCommon", result.get("common"));
    }

    /**
     * Verify proper merging order:
     * <ol>
     *   <li>default map entries are added first</li>
     *   <li>context map entries override defaults</li>
     *   <li>instance map entries override both</li>
     * </ol>
     */
    @Test
    void getEffectiveConverterMap_mergesMapsWithCorrectPrecedence() {
        // 1. default map
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("key1", "default1");
        defaultMap.put("shared", "defaultShared");
        layout.setDefaultMap(defaultMap);
        // 2. context map
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("key2", "context2");
        // should override default for "shared"
        contextMap.put("shared", "contextShared");
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(contextMap);
        // 3. instance map
        layout.instanceConverterMap.put("key3", "instance3");
        // highest precedence
        layout.instanceConverterMap.put("shared", "instanceShared");
        Map<String, String> result = layout.getEffectiveConverterMap();
        // Expected size: 4 distinct keys
        assertEquals(4, result.size());
        // Verify values according to precedence rules
        assertEquals("default1", result.get("key1"));
        assertEquals("context2", result.get("key2"));
        assertEquals("instance3", result.get("key3"));
        assertEquals("instanceShared", result.get("shared"));
    }

    /**
     * The map returned by {@code getEffectiveConverterMap()} must be a new instance.
     * Mutating it must not affect the layout's internal maps.
     */
    @Test
    void getEffectiveConverterMap_returnsIndependentMap() {
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("a", "1");
        layout.setDefaultMap(defaultMap);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(null);
        layout.instanceConverterMap.put("b", "2");
        Map<String, String> effective = layout.getEffectiveConverterMap();
        // modify the returned map
        effective.put("c", "3");
        // The layout's internal maps must remain unchanged.
        assertNull(layout.instanceConverterMap.get("c"));
        assertNull(layout.getDefaultConverterMap().get("c"));
        // original entries remain 2, plus the added one
        assertEquals(2, effective.size() - 1);
    }

    /**
     * Branch‑coverage scenarios covering all combinations of default, context
     * and instance maps (including null and empty cases) and the precedence
     * rules.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideEffectiveMapCases")
    void getEffectiveConverterMap_branchCoverage(String description, Map<String, String> defaultMap, Map<String, String> contextMap, Map<String, String> instanceMap, Map<String, String> expected) {
        // ----- arrange ------------------------------------------------
        // may be null
        layout.setDefaultMap(defaultMap);
        // Mock the context registry object (may be null)
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(contextMap);
        // Populate the instance map (may be empty)
        layout.instanceConverterMap.clear();
        if (instanceMap != null) {
            layout.instanceConverterMap.putAll(instanceMap);
        }
        // ----- act ----------------------------------------------------
        Map<String, String> result = layout.getEffectiveConverterMap();
        // ----- assert -------------------------------------------------
        assertEquals(expected, result, description);
    }

    /**
     * If {@code instanceConverterMap} is {@code null}, the final {@code putAll}
     * call throws a {@link NullPointerException}.
     */
    @Test
    void getEffectiveConverterMap_instanceMapNull_throwsNPE() {
        // Force the internal instance map to null.
        layout.instanceConverterMap = null;
        // Default and context maps are irrelevant – they can be null.
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(null);
        layout.setDefaultMap(null);
        assertThrows(NullPointerException.class, layout::getEffectiveConverterMap, "Expected NPE when instanceConverterMap is null");
    }

    /**
     * If the object stored under {@link CoreConstants#PATTERN_RULE_REGISTRY}
     * is not a {@code Map<String,String>}, a {@link ClassCastException}
     * should be thrown during the cast.
     */
    @Test
    void getEffectiveConverterMap_contextRegistryNotMap_throwsClassCastException() {
        // Return a non‑map object from the context.
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn("I am not a map");
        // Default map can be null; instance map empty.
        layout.setDefaultMap(null);
        layout.instanceConverterMap.clear();
        assertThrows(ClassCastException.class, layout::getEffectiveConverterMap, "Expected ClassCastException when context registry object is not a Map");
    }
}
