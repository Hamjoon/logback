package ch.qos.logback.core.html;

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

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getEffectiveConverterMap_Test {

    private TestHTMLLayoutBase layout;

    @Mock
    private Context mockContext;

    /**
     * Simple concrete subclass used for most test scenarios.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<String> {

        private Map<String, String> defaultMap;

        void setDefaultMap(Map<String, String> map) {
            this.defaultMap = map;
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return defaultMap;
        }

        // Remaining abstract members are irrelevant for these tests.
        @Override
        public String getContentType() {
            return null;
        }

        @Override
        public String getFileHeader() {
            return null;
        }

        @Override
        public String getFileFooter() {
            return null;
        }

        @Override
        public String getPattern() {
            return null;
        }

        @Override
        public void start() {
        }

        // Layout requires implementation of doLayout(String)
        @Override
        public String doLayout(String event) {
            return null;
        }
    }

    /**
     * Subclass that deliberately throws an exception from {@code getDefaultConverterMap()}.
     */
    private static class ExceptionThrowingHTMLLayoutBase extends HTMLLayoutBase<String> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            throw new IllegalStateException("forced exception");
        }

        // Remaining abstract members are irrelevant for this test.
        @Override
        public String getContentType() {
            return null;
        }

        @Override
        public String getFileHeader() {
            return null;
        }

        @Override
        public String getFileFooter() {
            return null;
        }

        @Override
        public String getPattern() {
            return null;
        }

        @Override
        public void start() {
        }

        // Required by Layout interface
        @Override
        public String doLayout(String event) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayoutBase();
        // By default the layout has no default map and no context.
        layout.setDefaultMap(null);
        layout.setContext(null);
    }

    @Test
    void whenBothDefaultAndContextMapsAreNull_thenResultIsEmpty() {
        // Arrange: default map = null, context = null (already the default state).
        // Act
        Map<String, String> result = layout.getEffectiveConverterMap();
        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Result map should be empty when no defaults or context are provided");
    }

    @Test
    void whenOnlyDefaultMapIsPresent_thenResultContainsDefaultEntries() {
        // Arrange
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("dKey1", "dVal1");
        defaultMap.put("dKey2", "dVal2");
        layout.setDefaultMap(defaultMap);
        // No context set (null)
        // Act
        Map<String, String> result = layout.getEffectiveConverterMap();
        // Assert
        assertEquals(defaultMap, result, "Result should be exactly the default map when context is absent");
    }

    @Test
    void whenOnlyContextMapIsPresent_thenResultContainsContextEntries() {
        // Arrange
        layout.setDefaultMap(null);
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("cKey1", "cVal1");
        contextMap.put("cKey2", "cVal2");
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(contextMap);
        layout.setContext(mockContext);
        // Act
        Map<String, String> result = layout.getEffectiveConverterMap();
        // Assert
        assertEquals(contextMap, result, "Result should be exactly the context map when default map is absent");
    }

    @Test
    void whenBothMapsArePresent_contextOverridesDefaultOnKeyCollision() {
        // Arrange default map
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("commonKey", "defaultVal");
        defaultMap.put("defaultOnly", "defOnly");
        layout.setDefaultMap(defaultMap);
        // Arrange context map with a colliding key
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("commonKey", "contextVal");
        contextMap.put("contextOnly", "ctxOnly");
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(contextMap);
        layout.setContext(mockContext);
        // Act
        Map<String, String> result = layout.getEffectiveConverterMap();
        // Assert
        assertEquals(3, result.size(), "Result map should contain three distinct keys");
        assertEquals("contextVal", result.get("commonKey"), "Context value should override default value for colliding key");
        assertEquals("defOnly", result.get("defaultOnly"), "Default‑only entry should be present");
        assertEquals("ctxOnly", result.get("contextOnly"), "Context‑only entry should be present");
    }

    /**
     * Context's registry object is null → only default entries survive.
     */
    @Test
    void whenContextRegistryIsNull_thenResultContainsOnlyDefaultEntries() {
        // Arrange default map
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("dKey", "dValue");
        layout.setDefaultMap(defaultMap);
        // Context exists but returns null for the registry object
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(null);
        layout.setContext(mockContext);
        // Act
        Map<String, String> result = layout.getEffectiveConverterMap();
        // Assert
        assertEquals(defaultMap, result, "When the context registry is null, only default entries should be present");
    }

    /**
     * Both maps present with distinct keys → union of both maps.
     */
    @Test
    void whenBothMapsArePresent_andKeysAreDistinct_resultIsUnion() {
        // Arrange default map
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("dKey", "dValue");
        layout.setDefaultMap(defaultMap);
        // Arrange context map with a different key
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("cKey", "cValue");
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(contextMap);
        layout.setContext(mockContext);
        // Act
        Map<String, String> result = layout.getEffectiveConverterMap();
        // Assert
        Map<String, String> expected = new HashMap<>();
        expected.putAll(defaultMap);
        expected.putAll(contextMap);
        assertEquals(expected, result, "Result should contain the union of default and context entries");
    }

    /**
     * Overlapping key → context value overrides default value.
     */
    @Test
    void whenBothMapsContainOverlappingKey_contextOverridesDefault() {
        // Arrange default map
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("shared", "defaultValue");
        defaultMap.put("dOnly", "dOnlyValue");
        layout.setDefaultMap(defaultMap);
        // Arrange context map with overlapping key
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("shared", "contextValue");
        contextMap.put("cOnly", "cOnlyValue");
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(contextMap);
        layout.setContext(mockContext);
        // Act
        Map<String, String> result = layout.getEffectiveConverterMap();
        // Assert
        assertEquals(3, result.size(), "Result map should contain three distinct keys");
        assertEquals("contextValue", result.get("shared"), "Context value should override default value for colliding key");
        assertEquals("dOnlyValue", result.get("dOnly"), "Default‑only entry should be present");
        assertEquals("cOnlyValue", result.get("cOnly"), "Context‑only entry should be present");
    }

    /**
     * getDefaultConverterMap() throws IllegalStateException → exception propagates.
     */
    @Test
    void whenDefaultMapThrowsException_exceptionPropagates() {
        // Arrange a layout that throws from getDefaultConverterMap()
        ExceptionThrowingHTMLLayoutBase exceptionLayout = new ExceptionThrowingHTMLLayoutBase();
        // context irrelevant for this test
        exceptionLayout.setContext(null);
        // Act & Assert
        IllegalStateException thrown = assertThrows(IllegalStateException.class, exceptionLayout::getEffectiveConverterMap, "Exception from getDefaultConverterMap() should propagate unchanged");
        assertEquals("forced exception", thrown.getMessage());
    }
}
