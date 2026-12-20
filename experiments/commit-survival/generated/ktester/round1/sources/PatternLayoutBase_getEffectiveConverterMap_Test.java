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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_getEffectiveConverterMap_Test {

    private TestPatternLayout layout;

    @Mock
    private Context mockContext;

    /**
     * Concrete subclass used only for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        private Map<String, String> defaultMap = null;

        /**
         * Allows the test to inject a default map.
         */
        void setDefaultMap(Map<String, String> map) {
            this.defaultMap = map;
        }

        /**
         * Allows the test to inject entries into the instance map.
         */
        void putInstanceEntry(String key, String value) {
            this.instanceConverterMap.put(key, value);
        }

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return defaultMap;
        }

        // The remaining abstract methods are not needed for the current tests.
        @Override
        public Map<String, String> getInstanceConverterMap() {
            return instanceConverterMap;
        }

        @Override
        public String getPattern() {
            return null;
        }

        @Override
        public String getPresentationHeader() {
            return null;
        }

        @Override
        public boolean isOutputPatternAsHeader() {
            return false;
        }

        @Override
        protected String getPresentationHeaderPrefix() {
            return null;
        }

        @Override
        protected void setContextForConverters(Converter<String> head) {
            /* no‑op */
        }

        @Override
        public void start() {
            /* no‑op */
        }

        @Override
        public String toString() {
            return "TestPatternLayout";
        }

        @Override
        protected String writeLoopOnConverters(String event) {
            return null;
        }

        // -----------------------------------------------------------------
        // LayoutBase requires a concrete implementation of doLayout.
        // It is not used by the tests, so a simple stub returning null is sufficient.
        // -----------------------------------------------------------------
        @Override
        public String doLayout(String event) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestPatternLayout();
        layout.setContext(mockContext);
    }

    /**
     * Supplies the scenarios described in the JSON test cases.
     *
     * @return a stream of {@link Arguments} for the parameterized test.
     */
    private static Stream<Arguments> provideEffectiveMapScenarios() {
        // Helper maps – immutable for readability.
        Map<String, String> defaultOnly = Map.of("kDefault", "defaultValue");
        Map<String, String> contextOnly = Map.of("kContext", "contextValue");
        Map<String, String> instanceOnly = Map.of("kInstance", "instanceValue");
        Map<String, String> overlappingDefault = Map.of("k", "defaultValue");
        Map<String, String> overlappingContext = Map.of("k", "contextValue");
        Map<String, String> overlappingInstance = Map.of("k", "instanceValue");
        return Stream.of(// 1. All three maps are present with distinct keys.
        Arguments.of("All three maps are present (default, context, instance) – distinct keys", defaultOnly, contextOnly, instanceOnly, Map.of("kDefault", "defaultValue", "kContext", "contextValue", "kInstance", "instanceValue")), // 2. All sources are absent.
        Arguments.of("All sources are absent – defaultMap null, context null, instance empty", null, null, null, Map.of()), // 3. Only the default map is provided.
        Arguments.of("Only default map is provided", defaultOnly, null, null, defaultOnly), // 4. Context present but its PATTERN_RULE_REGISTRY attribute is null.
        Arguments.of("Context map attribute is null (context present but returns null)", null, null, null, Map.of()), // 5. Only the context map is present.
        Arguments.of("Only context map is present", null, contextOnly, null, contextOnly), // 6. All three maps contain the same key "k" with different values.
        Arguments.of("All three maps contain the same key 'k' – instance map should win", overlappingDefault, overlappingContext, overlappingInstance, Map.of("k", "instanceValue")), // 7. Context map is present but empty.
        Arguments.of("Context map is empty – should result in empty effective map when others are null", null, Map.of(), null, Map.of()));
    }

    @Test
    void whenAllMapsAreNull_thenEffectiveMapIsEmpty() {
        // default map = null (default)
        // context map = null
        // instance map = empty (default)
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(null);
        Map<String, String> effective = layout.getEffectiveConverterMap();
        assertTrue(effective.isEmpty(), "Effective map should be empty when no maps are provided");
    }

    @Test
    void defaultMapIsReturnedWhenNoContextOrInstanceMap() {
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("dKey", "dVal");
        layout.setDefaultMap(defaultMap);
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(null);
        Map<String, String> effective = layout.getEffectiveConverterMap();
        assertEquals(1, effective.size());
        assertEquals("dVal", effective.get("dKey"));
    }

    @Test
    void contextMapOverridesDefaultMap() {
        // default map
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("key", "default");
        layout.setDefaultMap(defaultMap);
        // context map (more specific)
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("key", "context");
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(contextMap);
        Map<String, String> effective = layout.getEffectiveConverterMap();
        assertEquals(1, effective.size());
        assertEquals("context", effective.get("key"), "Context map should override default map");
    }

    @Test
    void instanceMapOverridesBothDefaultAndContextMaps() {
        // default map
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("shared", "default");
        defaultMap.put("onlyDefault", "value");
        layout.setDefaultMap(defaultMap);
        // context map
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("shared", "context");
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(contextMap);
        // instance map (most specific)
        layout.putInstanceEntry("shared", "instance");
        layout.putInstanceEntry("onlyInstance", "value");
        Map<String, String> effective = layout.getEffectiveConverterMap();
        // Verify that the most specific values win
        assertEquals(3, effective.size());
        assertEquals("instance", effective.get("shared"));
        assertEquals("value", effective.get("onlyDefault"));
        assertEquals("value", effective.get("onlyInstance"));
    }

    /**
     * Executes a matrix of scenarios derived from the JSON test specification.
     *
     * @param description   a short textual description of the scenario
     * @param defaultMap    the map returned by {@code getDefaultConverterMap()} (null = absent)
     * @param contextMap    the map stored in the context under {@link CoreConstants#PATTERN_RULE_REGISTRY}
     * @param instanceMap   entries that should be added to the instance map
     * @param expected      the map we expect {@code getEffectiveConverterMap()} to return
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideEffectiveMapScenarios")
    void effectiveMapMergesAccordingToSpecification(String description, Map<String, String> defaultMap, Map<String, String> contextMap, Map<String, String> instanceMap, Map<String, String> expected) {
        // Reset mock interactions for each scenario.
        reset(mockContext);
        // 1️⃣ Default map
        layout.setDefaultMap(defaultMap);
        // 2️⃣ Context map (may be null, empty, or contain entries)
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(contextMap);
        // 3️⃣ Instance map entries
        if (instanceMap != null) {
            instanceMap.forEach(layout::putInstanceEntry);
        }
        // Execute method under test.
        Map<String, String> actual = layout.getEffectiveConverterMap();
        // Verify result matches expectation.
        assertEquals(expected, actual, description);
    }
}
