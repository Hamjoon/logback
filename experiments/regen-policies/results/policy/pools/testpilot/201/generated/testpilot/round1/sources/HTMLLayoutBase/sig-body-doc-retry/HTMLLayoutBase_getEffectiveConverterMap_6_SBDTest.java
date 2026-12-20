package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getEffectiveConverterMap_6_SBDTest {

    /**
     * A minimal concrete subclass of {@link HTMLLayoutBase} that supplies a default
     * converter map. The generic type parameter is {@code Object} because the
     * concrete event type is irrelevant for this test.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        /**
         * The signature of the method in {@link HTMLLayoutBase} uses the raw
         * {@link DynamicConverter} type (no generic argument). Therefore we must
         * match that exact signature here.
         */
        @Override
        public Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            Map<String, Supplier<DynamicConverter>> map = new HashMap<>();

            // default converter for key "default"
            map.put("default", () -> new DummyConverter("default"));

            // a key that will also appear in the context map to test overriding
            map.put("common", () -> new DummyConverter("default-common"));
            return map;
        }

        // The remaining abstract methods are not used in this test.
        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }
    }

    /**
     * Simple {@link DynamicConverter} implementation that records the name it was
     * created with. This allows us to distinguish between the default and context
     * suppliers in the assertions.
     */
    private static class DummyConverter extends DynamicConverter<Object> {
        private final String name;

        DummyConverter(String name) {
            this.name = name;
        }

        @Override
        public String convert(Object event) {
            return name;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // Arrange – create the layout instance and a mock Context
        TestHTMLLayout layout = new TestHTMLLayout();

        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Context‑supplied map: one unique key and one that collides with the default map
        Map<String, Supplier<DynamicConverter>> contextMap = new HashMap<>();
        contextMap.put("context", () -> new DummyConverter("context"));
        contextMap.put("common", () -> new DummyConverter("context-common")); // should override default

        // Configure the mock to return the context map when asked for the registry object
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS))
               .thenReturn(contextMap);

        // Act – retrieve the effective map
        Map<String, Supplier<DynamicConverter>> effectiveMap = layout.getEffectiveConverterMap();

        // Assert – the map should contain all three distinct keys
        assertThat(effectiveMap.keySet(), containsInAnyOrder("default", "context", "common"));
        assertEquals(3, effectiveMap.size());

        // Verify that the supplier for "default" comes from the default map
        DynamicConverter defaultConv = effectiveMap.get("default").get();
        assertThat(defaultConv, instanceOf(DummyConverter.class));
        assertEquals("default", ((DummyConverter) defaultConv).getName());

        // Verify that the supplier for "context" comes from the context map
        DynamicConverter contextConv = effectiveMap.get("context").get();
        assertThat(contextConv, instanceOf(DummyConverter.class));
        assertEquals("context", ((DummyConverter) contextConv).getName());

        // Verify that the "common" key was overridden by the context map
        DynamicConverter commonConv = effectiveMap.get("common").get();
        assertThat(commonConv, instanceOf(DummyConverter.class));
        assertEquals("context-common", ((DummyConverter) commonConv).getName());
    }
}
