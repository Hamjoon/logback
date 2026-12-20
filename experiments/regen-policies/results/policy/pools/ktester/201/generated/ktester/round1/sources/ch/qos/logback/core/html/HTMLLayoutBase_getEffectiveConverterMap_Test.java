package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getEffectiveConverterMap_Test {

    @Mock
    Context // mocked Logback Context
    mockContext;

    // instance under test
    private TestHTMLLayout layout;

    private Map<String, Supplier<DynamicConverter>> defaultMap;

    private Map<String, Supplier<DynamicConverter>> contextMap;

    /**
     * Concrete subclass used for testing – it simply returns a configurable default map.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<String> {

        private final Map<String, Supplier<DynamicConverter>> defaultMap;

        TestHTMLLayout(Map<String, Supplier<DynamicConverter>> defaultMap) {
            this.defaultMap = defaultMap;
        }

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            return defaultMap;
        }

        /**
         * Minimal implementation of the abstract {@code doLayout} method required by
         * {@link HTMLLayoutBase}. The actual layout content is irrelevant for the tests
         * that focus on {@code getEffectiveConverterMap()}, so we simply return {@code null}.
         */
        @Override
        public String doLayout(String event) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise fresh maps for each test
        defaultMap = new HashMap<>();
        contextMap = new HashMap<>();
        // create a layout instance – the default map will be injected later in each test
        layout = new TestHTMLLayout(null);
        layout.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockContext);
    }

    /**
     * Helper that creates a simple Supplier returning a mocked DynamicConverter.
     */
    private Supplier<DynamicConverter> dummySupplier() {
        @SuppressWarnings("unchecked")
        DynamicConverter<String> mockConverter = mock(DynamicConverter.class);
        return () -> mockConverter;
    }

    @Test
    void whenBothMapsNull_thenResultIsEmpty() {
        // defaultMap stays null, context returns null for the registry object
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(null);
        // default map = null
        layout = new TestHTMLLayout(null);
        layout.setContext(mockContext);
        Map<String, Supplier<DynamicConverter>> result = layout.getEffectiveConverterMap();
        assertNotNull(result, "Result map must never be null");
        assertTrue(result.isEmpty(), "Result map should be empty when no sources are provided");
    }

    @Test
    void whenOnlyDefaultMapPresent_thenResultContainsDefaultEntries() {
        // populate default map
        defaultMap.put("def1", dummySupplier());
        defaultMap.put("def2", dummySupplier());
        // context returns null
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(null);
        layout = new TestHTMLLayout(defaultMap);
        layout.setContext(mockContext);
        Map<String, Supplier<DynamicConverter>> result = layout.getEffectiveConverterMap();
        assertEquals(2, result.size(), "Result map should contain exactly the default entries");
        assertTrue(result.keySet().containsAll(defaultMap.keySet()));
        assertEquals(defaultMap, result);
    }

    @Test
    void whenOnlyContextMapPresent_thenResultContainsContextEntries() {
        // default map is null
        // populate context map
        contextMap.put("ctx1", dummySupplier());
        contextMap.put("ctx2", dummySupplier());
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(contextMap);
        layout = new TestHTMLLayout(null);
        layout.setContext(mockContext);
        Map<String, Supplier<DynamicConverter>> result = layout.getEffectiveConverterMap();
        assertEquals(2, result.size(), "Result map should contain exactly the context entries");
        assertTrue(result.keySet().containsAll(contextMap.keySet()));
        assertEquals(contextMap, result);
    }

    @Test
    void whenBothMapsPresent_contextOverridesDefault() {
        // default map entries
        // will be overridden
        defaultMap.put("common", dummySupplier());
        defaultMap.put("defOnly", dummySupplier());
        // context map entries
        // overrides default "common"
        contextMap.put("common", dummySupplier());
        contextMap.put("ctxOnly", dummySupplier());
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(contextMap);
        layout = new TestHTMLLayout(defaultMap);
        layout.setContext(mockContext);
        Map<String, Supplier<DynamicConverter>> result = layout.getEffectiveConverterMap();
        // Expected keys: defOnly, ctxOnly, common (from context)
        assertEquals(3, result.size(), "Result map should contain merged entries with context overriding defaults");
        assertTrue(result.containsKey("defOnly"));
        assertTrue(result.containsKey("ctxOnly"));
        assertTrue(result.containsKey("common"));
        // Verify that the supplier for "common" comes from the context map
        assertSame(contextMap.get("common"), result.get("common"), "Context supplier should override the default one for the same key");
    }

    @Test
    void whenContextMapAttributeIsNull_thenOnlyDefaultEntriesReturned() {
        // default map with a single entry
        defaultMap.put("defaultKey", dummySupplier());
        // context attribute is null
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn(null);
        layout = new TestHTMLLayout(defaultMap);
        layout.setContext(mockContext);
        Map<String, Supplier<DynamicConverter>> result = layout.getEffectiveConverterMap();
        assertEquals(1, result.size(), "Only the default entry should be present");
        assertTrue(result.containsKey("defaultKey"));
        assertEquals(defaultMap, result);
    }

    @Test
    void whenContextIsNull_thenOnlyDefaultEntriesReturned() {
        // default map with a single entry
        defaultMap.put("defaultKey", dummySupplier());
        // No context at all
        layout = new TestHTMLLayout(defaultMap);
        // explicitly set to null
        layout.setContext(null);
        Map<String, Supplier<DynamicConverter>> result = layout.getEffectiveConverterMap();
        assertEquals(1, result.size(), "Only the default entry should be present when context is null");
        assertTrue(result.containsKey("defaultKey"));
        assertEquals(defaultMap, result);
    }

    @Test
    void whenContextMapHasWrongType_thenClassCastException() {
        // default map is irrelevant for this test
        layout = new TestHTMLLayout(null);
        layout.setContext(mockContext);
        // Return an object of an incompatible type (e.g., a String)
        when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS)).thenReturn("I am not a map");
        // The method performs an unchecked cast; we expect a ClassCastException
        assertThrows(ClassCastException.class, () -> layout.getEffectiveConverterMap(), "A ClassCastException should be thrown when the context attribute is of the wrong type");
    }
}
