package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class HTMLLayoutBase_getEffectiveConverterMap_6_SBDTest {

    @Test
    public void testGetEffectiveConverterMap() {
        // default converter map supplied by the layout
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("a", "A");
        defaultMap.put("b", "B");

        // map stored in the Context (more specific)
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("b", "B2"); // overrides default entry for "b"
        contextMap.put("c", "C");  // new entry

        // mock Context to return the contextMap when asked for the pattern rule registry
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY))
               .thenReturn(contextMap);

        // concrete instance of HTMLLayoutBase with overridden getDefaultConverterMap()
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                return defaultMap;
            }

            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }
        };
        layout.setContext(mockContext);

        // invoke the method under test
        Map<String, String> effective = layout.getEffectiveConverterMap();

        // verify that the maps were merged correctly
        assertEquals(3, effective.size());
        assertEquals("A", effective.get("a"));   // from default map
        assertEquals("B2", effective.get("b"));  // overridden by context map
        assertEquals("C", effective.get("c"));   // from context map
    }
}
