package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_getEffectiveConverterMap_6_SBDTest {

    /**
     * Minimal concrete subclass of {@link HTMLLayoutBase} that supplies a default
     * converter map and implements the abstract methods with no‑op behaviour.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String getContentType() {
            return "text/html";
        }

        @Override
        public String getPattern() {
            return null;
        }

        @Override
        public void setPattern(String pattern) {
            // no‑op for the test
        }

        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            map.put("a", "converter.A");
            map.put("b", "converter.B");
            return map;
        }

        @Override
        public String doLayout(Object event) {
            // Simple no‑op implementation for testing purposes
            return "";
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // Arrange: create layout and a mocked context containing a custom map
        TestHTMLLayout layout = new TestHTMLLayout();

        @SuppressWarnings("unchecked")
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("b", "converter.B2"); // should override default entry for "b"
        contextMap.put("c", "converter.C"); // new entry not present in defaults

        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY))
               .thenReturn(contextMap);

        layout.setContext(mockContext);

        // Act: retrieve the effective map
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // Assert: defaults are present, context overrides defaults, and new entries are added
        assertEquals("Effective map should contain three entries", 3, effectiveMap.size());
        assertEquals("Default entry 'a' must be present", "converter.A", effectiveMap.get("a"));
        assertEquals("Context entry should override default for key 'b'", "converter.B2", effectiveMap.get("b"));
        assertEquals("Context‑only entry 'c' must be present", "converter.C", effectiveMap.get("c"));
    }
}
