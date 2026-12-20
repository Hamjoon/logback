package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBase_getEffectiveConverterMap_6_SBTest {

    /**
     * A minimal concrete subclass of {@link HTMLLayoutBase} that supplies a
     * deterministic default converter map, a content type, and a trivial
     * {@code doLayout} implementation.  This allows us to exercise
     * {@code getEffectiveConverterMap()} without pulling in the full HTML
     * layout implementation.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            map.put("d", "defaultDate");
            map.put("p", "defaultLevel");
            return map;
        }

        @Override
        public String getContentType() {
            return "text/html";
        }

        // HTMLLayoutBase is abstract and requires a concrete doLayout implementation.
        @Override
        public String doLayout(Object event) {
            // For the purpose of this test the actual layout content is irrelevant.
            return "";
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // Arrange – create layout and mock context
        TestHTMLLayout layout = new TestHTMLLayout();

        Map<String, String> contextMap = new HashMap<>();
        // entry that overrides a default entry
        contextMap.put("p", "contextLevel");
        // entry that is only present in the context map
        contextMap.put("c", "contextCustom");

        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY))
               .thenReturn(contextMap);

        layout.setContext(mockContext);

        // Act – retrieve the effective map
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // Assert – default entries are present, context overrides default,
        // and context‑only entries are added.
        assertThat(effectiveMap, aMapWithSize(3));
        assertThat(effectiveMap, hasEntry("d", "defaultDate"));          // from default map
        assertThat(effectiveMap, hasEntry("p", "contextLevel"));        // overridden by context
        assertThat(effectiveMap, hasEntry("c", "contextCustom"));       // from context map only
    }
}
