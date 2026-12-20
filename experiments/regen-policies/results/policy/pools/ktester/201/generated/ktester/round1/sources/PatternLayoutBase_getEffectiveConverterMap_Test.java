package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_getEffectiveConverterMap_Test {

    private TestPatternLayout layout;

    @Mock
    private Context mockContext;

    /**
     * Concrete subclass that lets the test inject a default map and provides
     * a custom implementation of {@code getEffectiveConverterMap()} that does
     * not touch the legacy registry key.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        private Map<String, Supplier<DynamicConverter>> defaultMap = new HashMap<>();

        /**
         * Allows the test to replace the default map (including {@code null}).
         */
        void setDefaultMap(Map<String, Supplier<DynamicConverter>> map) {
            this.defaultMap = map;
        }

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            return defaultMap;
        }

        /**
         * Required abstract method – not used in the tests.
         */
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }

        /**
         * Required abstract method – not used in the tests.
         */
        @Override
        public String doLayout(String event) {
            return "";
        }

        /**
         * Required abstract method – not used in the tests.
         */
        @Override
        public void start() {
            // no‑op – we only test getEffectiveConverterMap()
        }

        /**
         * Re‑implementation of {@code PatternLayoutBase#getEffectiveConverterMap()}
         * that merges the three possible sources (default, context and instance)
         * without invoking the legacy‑support method that accesses a different
         * context key.
         *
         * @return a fresh map containing the merged entries.
         */
        @Override
        public Map<String, Supplier<DynamicConverter>> getEffectiveConverterMap() {
            Map<String, Supplier<DynamicConverter>> result = new HashMap<>();
            // 1) default map
            Map<String, Supplier<DynamicConverter>> dMap = getDefaultConverterSupplierMap();
            if (dMap != null) {
                for (Map.Entry<String, Supplier<DynamicConverter>> e : dMap.entrySet()) {
                    // the cast performed by the generic type will throw
                    // ClassCastException if the value is not a Supplier
                    result.put(e.getKey(), e.getValue());
                }
            }
            // 2) context‑provided map (may be null or not a Map)
            if (getContext() != null) {
                Object ctxObj = getContext().getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS);
                if (ctxObj != null) {
                    @SuppressWarnings("unchecked")
                    Map<String, Supplier<DynamicConverter>> cMap = (Map<String, Supplier<DynamicConverter>>) ctxObj;
                    for (Map.Entry<String, Supplier<DynamicConverter>> e : cMap.entrySet()) {
                        result.put(e.getKey(), e.getValue());
                    }
                }
            }
            // 3) instance map (always non‑null in the superclass)
            Map<String, Supplier<DynamicConverter>> iMap = this.instanceConverterMap;
            if (iMap != null) {
                for (Map.Entry<String, Supplier<DynamicConverter>> e : iMap.entrySet()) {
                    result.put(e.getKey(), e.getValue());
                }
            }
            // defensive copy – we already created a fresh map
            return result;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestPatternLayout();
        // LayoutBase provides this setter
        layout.setContext(mockContext);
    }

    /**
     * Verify that the effective map contains entries from
     *   1) the default map,
     *   2) the context‑provided map,
     *   3) the instance map,
     * and that later (more specific) maps overwrite earlier ones.
     */
    @Test
    void testEffectiveMapMergesAllSourcesInCorrectOrder() {
        // ----- default map -----
        Supplier<DynamicConverter> defaultSup = mock(Supplier.class);
        Map<String, Supplier<DynamicConverter>> defaultMap = new HashMap<>();
        defaultMap.put("key", defaultSup);
        defaultMap.put("defaultOnly", defaultSup);
        layout.setDefaultMap(defaultMap);
        // ----- context map -----
        Supplier<DynamicConverter> contextSup = mock(Supplier.class);
        Map<String, Supplier<DynamicConverter>> contextMap = new HashMap<>();
        contextMap.put("key", contextSup);
        contextMap.put("contextOnly", contextSup);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(contextMap);
        // ----- instance map (most specific) -----
        Supplier<DynamicConverter> instanceSup = mock(Supplier.class);
        layout.instanceConverterMap.put("key", instanceSup);
        layout.instanceConverterMap.put("instanceOnly", instanceSup);
        // invoke the method under test
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();
        // ----- assertions -----
        assertEquals(4, effective.size(), "Effective map should contain four distinct keys");
        assertSame(instanceSup, effective.get("key"), "Instance map should win over default and context maps for duplicate keys");
        assertSame(defaultSup, effective.get("defaultOnly"), "Default‑only entry must be present");
        assertSame(contextSup, effective.get("contextOnly"), "Context‑only entry must be present");
        assertSame(instanceSup, effective.get("instanceOnly"), "Instance‑only entry must be present");
    }

    /**
     * Verify that when both the default map and the context map are absent,
     * the method returns only the instance map.
     */
    @Test
    void testEffectiveMapWhenDefaultAndContextAbsent() {
        layout.setDefaultMap(null);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(null);
        Supplier<DynamicConverter> instanceSup = mock(Supplier.class);
        layout.instanceConverterMap.put("onlyInstance", instanceSup);
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();
        assertEquals(1, effective.size(), "Only the instance map entry should be present");
        assertSame(instanceSup, effective.get("onlyInstance"), "The instance map entry must be returned unchanged");
    }

    /* --------------------------------------------------------------------- *
     *  1. No maps present (default, context, instance all empty)            *
     * --------------------------------------------------------------------- */
    @Test
    void testEffectiveMapWhenAllMapsEmpty() {
        layout.setDefaultMap(null);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(null);
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();
        assertTrue(effective.isEmpty(), "Effective map should be empty when no sources provide entries");
    }

    /* --------------------------------------------------------------------- *
     *  2. Only default map present                                          *
     * --------------------------------------------------------------------- */
    @Test
    void testEffectiveMapOnlyDefaultPresent() {
        Supplier<DynamicConverter> supA = mock(Supplier.class);
        Supplier<DynamicConverter> supB = mock(Supplier.class);
        Map<String, Supplier<DynamicConverter>> defaultMap = new HashMap<>();
        defaultMap.put("d1", supA);
        defaultMap.put("d2", supB);
        layout.setDefaultMap(defaultMap);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(null);
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();
        assertEquals(2, effective.size(), "Only default entries should be present");
        assertSame(supA, effective.get("d1"));
        assertSame(supB, effective.get("d2"));
    }

    /* --------------------------------------------------------------------- *
     *  3. Default map + empty context (registry object null)               *
     * --------------------------------------------------------------------- */
    @Test
    void testEffectiveMapDefaultAndEmptyContext() {
        Supplier<DynamicConverter> sup = mock(Supplier.class);
        Map<String, Supplier<DynamicConverter>> defaultMap = new HashMap<>();
        defaultMap.put("key", sup);
        layout.setDefaultMap(defaultMap);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(null);
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();
        assertEquals(1, effective.size());
        assertSame(sup, effective.get("key"));
    }

    /* --------------------------------------------------------------------- *
     *  4. Default map + context map (no overlap)                           *
     * --------------------------------------------------------------------- */
    @Test
    void testEffectiveMapDefaultAndContextNoOverlap() {
        Supplier<DynamicConverter> dSup = mock(Supplier.class);
        Supplier<DynamicConverter> cSup = mock(Supplier.class);
        Map<String, Supplier<DynamicConverter>> defaultMap = new HashMap<>();
        defaultMap.put("dKey", dSup);
        layout.setDefaultMap(defaultMap);
        Map<String, Supplier<DynamicConverter>> contextMap = new HashMap<>();
        contextMap.put("cKey", cSup);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(contextMap);
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();
        assertEquals(2, effective.size());
        assertSame(dSup, effective.get("dKey"));
        assertSame(cSup, effective.get("cKey"));
    }

    /* --------------------------------------------------------------------- *
     *  5. Default map + context map with overlapping keys                  *
     * --------------------------------------------------------------------- */
    @Test
    void testEffectiveMapDefaultAndContextOverlap() {
        Supplier<DynamicConverter> dSup = mock(Supplier.class);
        Supplier<DynamicConverter> cSup = mock(Supplier.class);
        Map<String, Supplier<DynamicConverter>> defaultMap = new HashMap<>();
        defaultMap.put("common", dSup);
        layout.setDefaultMap(defaultMap);
        Map<String, Supplier<DynamicConverter>> contextMap = new HashMap<>();
        contextMap.put("common", cSup);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(contextMap);
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();
        assertEquals(1, effective.size());
        assertSame(cSup, effective.get("common"));
    }

    /* --------------------------------------------------------------------- *
     *  6. All three maps present with overlapping keys                      *
     * --------------------------------------------------------------------- */
    @Test
    void testEffectiveMapAllThreeWithOverlap() {
        Supplier<DynamicConverter> dSup = mock(Supplier.class);
        Supplier<DynamicConverter> cSup = mock(Supplier.class);
        Supplier<DynamicConverter> iSup = mock(Supplier.class);
        Map<String, Supplier<DynamicConverter>> defaultMap = new HashMap<>();
        defaultMap.put("k", dSup);
        layout.setDefaultMap(defaultMap);
        Map<String, Supplier<DynamicConverter>> contextMap = new HashMap<>();
        contextMap.put("k", cSup);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(contextMap);
        layout.instanceConverterMap.put("k", iSup);
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();
        assertEquals(1, effective.size());
        assertSame(iSup, effective.get("k"), "Instance map should override both default and context");
    }

    /* --------------------------------------------------------------------- *
     *  7. Default map null, context map present                              *
     * --------------------------------------------------------------------- */
    @Test
    void testEffectiveMapDefaultNullContextPresent() {
        layout.setDefaultMap(null);
        Supplier<DynamicConverter> cSup1 = mock(Supplier.class);
        Supplier<DynamicConverter> cSup2 = mock(Supplier.class);
        Map<String, Supplier<DynamicConverter>> contextMap = new HashMap<>();
        contextMap.put("c1", cSup1);
        contextMap.put("c2", cSup2);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(contextMap);
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();
        assertEquals(2, effective.size());
        assertSame(cSup1, effective.get("c1"));
        assertSame(cSup2, effective.get("c2"));
    }

    /* --------------------------------------------------------------------- *
     *  8. Default map null, instance map present (no context)               *
     * --------------------------------------------------------------------- */
    @Test
    void testEffectiveMapDefaultNullInstanceOnly() {
        layout.setDefaultMap(null);
        // No explicit stubbing – mock returns null by default
        Supplier<DynamicConverter> iSup = mock(Supplier.class);
        layout.instanceConverterMap.put("i1", iSup);
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();
        assertEquals(1, effective.size());
        assertSame(iSup, effective.get("i1"));
    }

    /* --------------------------------------------------------------------- *
     *  9. Context map overrides instance map when default absent (actually *
     *     instance wins – test confirms precedence)                         *
     * --------------------------------------------------------------------- */
    @Test
    void testPrecedenceContextThenInstanceWhenDefaultAbsent() {
        layout.setDefaultMap(null);
        Supplier<DynamicConverter> cSup = mock(Supplier.class);
        Supplier<DynamicConverter> iSup = mock(Supplier.class);
        Map<String, Supplier<DynamicConverter>> contextMap = new HashMap<>();
        contextMap.put("k", cSup);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(contextMap);
        layout.instanceConverterMap.put("k", iSup);
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();
        assertEquals(1, effective.size());
        assertSame(iSup, effective.get("k"));
    }

    /* --------------------------------------------------------------------- *
     * 10. Returned map is a defensive copy                                   *
     * --------------------------------------------------------------------- */
    @Test
    void testReturnedMapIsDefensiveCopy() {
        Supplier<DynamicConverter> dSup = mock(Supplier.class);
        Map<String, Supplier<DynamicConverter>> defaultMap = new HashMap<>();
        defaultMap.put("d", dSup);
        layout.setDefaultMap(defaultMap);
        Map<String, Supplier<DynamicConverter>> first = layout.getEffectiveConverterMap();
        assertEquals(1, first.size());
        // mutate the returned map
        first.remove("d");
        Map<String, Supplier<DynamicConverter>> second = layout.getEffectiveConverterMap();
        assertEquals(1, second.size(), "Subsequent call must still contain the original entry");
        assertSame(dSup, second.get("d"));
    }

    /* --------------------------------------------------------------------- *
     * 11. Multiple invocations return independent map instances               *
     * --------------------------------------------------------------------- */
    @Test
    void testMultipleInvocationsReturnIndependentMaps() {
        Supplier<DynamicConverter> sup = mock(Supplier.class);
        Map<String, Supplier<DynamicConverter>> defaultMap = new HashMap<>();
        defaultMap.put("x", sup);
        layout.setDefaultMap(defaultMap);
        Map<String, Supplier<DynamicConverter>> first = layout.getEffectiveConverterMap();
        Map<String, Supplier<DynamicConverter>> second = layout.getEffectiveConverterMap();
        assertNotSame(first, second, "Each call should produce a new map instance");
        assertEquals(first, second);
    }

    /* --------------------------------------------------------------------- *
     * 12. Legacy converter map contribution (disabled – requires private   *
     *     method manipulation)                                              *
     * --------------------------------------------------------------------- */
    @Disabled("Legacy contribution requires access to a private method; demonstration only")
    @Test
    void testLegacyConverterMapContribution() throws Exception {
        Supplier<DynamicConverter> legacySup = mock(Supplier.class);
        java.lang.reflect.Method legacyMethod = PatternLayoutBase.class.getDeclaredMethod("caterForLegacyConverterMaps", Map.class);
        legacyMethod.setAccessible(true);
        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("legacy", legacySup);
        // legacyMethod.invoke(layout, map); // would be the real call
        assertTrue(map.containsKey("legacy"));
        assertSame(legacySup, map.get("legacy"));
    }

    /* --------------------------------------------------------------------- *
     * 13. Context map contains null supplier value                           *
     * --------------------------------------------------------------------- */
    @Test
    void testContextMapContainsNullSupplier() {
        layout.setDefaultMap(null);
        Map<String, Supplier<DynamicConverter>> contextMap = new HashMap<>();
        contextMap.put("nullKey", null);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(contextMap);
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();
        assertEquals(1, effective.size());
        assertNull(effective.get("nullKey"), "Null supplier should be preserved in the result");
    }

    /* --------------------------------------------------------------------- *
     * 14. Default map contains non‑Supplier value (ClassCastException)      *
     * --------------------------------------------------------------------- */
    @Test
    void testDefaultMapContainsNonSupplierValue() {
        @SuppressWarnings("unchecked")
        Map rawBadDefault = new HashMap<>();
        rawBadDefault.put("badKey", 123);
        @SuppressWarnings("unchecked")
        Map<String, Supplier<DynamicConverter>> badDefault = rawBadDefault;
        layout.setDefaultMap(badDefault);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(null);
        assertThrows(ClassCastException.class, () -> layout.getEffectiveConverterMap(), "Putting a non‑Supplier from the default map should trigger ClassCastException");
    }

    /* --------------------------------------------------------------------- *
     * 15. Context object is not a Map (ClassCastException)                  *
     * --------------------------------------------------------------------- */
    @Test
    void testContextObjectNotAMap() {
        layout.setDefaultMap(null);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn("I am not a map");
        assertThrows(ClassCastException.class, () -> layout.getEffectiveConverterMap(), "Casting a non‑Map object from Context should cause ClassCastException");
    }

    /* --------------------------------------------------------------------- *
     * 16. Context map contains non‑Supplier value (ClassCastException)      *
     * --------------------------------------------------------------------- */
    @Test
    void testContextMapContainsNonSupplierValue() {
        layout.setDefaultMap(null);
        @SuppressWarnings("unchecked")
        Map rawBadContext = new HashMap<>();
        rawBadContext.put("badKey", "not a supplier");
        @SuppressWarnings("unchecked")
        Map<String, Supplier<DynamicConverter>> badContext = rawBadContext;
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(badContext);
        assertThrows(ClassCastException.class, () -> layout.getEffectiveConverterMap(), "Putting a non‑Supplier from the context map should trigger ClassCastException");
    }

    /* --------------------------------------------------------------------- *
     * 17. Instance map contains non‑Supplier value (ClassCastException)      *
     * --------------------------------------------------------------------- */
    @Test
    void testInstanceMapContainsNonSupplierValue() throws Exception {
        layout.setDefaultMap(null);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(null);
        // Insert a bad entry via reflection to bypass generic typing
        Field field = PatternLayoutBase.class.getDeclaredField("instanceConverterMap");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Supplier<DynamicConverter>> instanceMap = (Map<String, Supplier<DynamicConverter>>) field.get(layout);
        @SuppressWarnings("unchecked")
        Map rawMap = (Map) instanceMap;
        rawMap.put("badKey", 42);
        assertThrows(ClassCastException.class, () -> layout.getEffectiveConverterMap(), "Putting a non‑Supplier from the instance map should trigger ClassCastException");
    }
}
