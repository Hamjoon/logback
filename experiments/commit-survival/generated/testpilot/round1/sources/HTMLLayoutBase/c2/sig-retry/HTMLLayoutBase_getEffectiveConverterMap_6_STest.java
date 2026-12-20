package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.ConverterUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code getEffectiveConverterMap()} method of {@link HTMLLayoutBase}.
 * The method should return a map that contains all entries from the default
 * converter map and should be a defensive copy (modifications to the returned
 * map must not affect the internal default map).
 */
public class HTMLLayoutBase_getEffectiveConverterMap_6_STest {

    @Test
    public void testGetEffectiveConverterMap() {
        // -----------------------------------------------------------------
        // Arrange – create a concrete instance of HTMLLayoutBase (it is abstract)
        // -----------------------------------------------------------------
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            @Override
            public String getHeader() {
                return null;
            }

            @Override
            public String getFooter() {
                return null;
            }

            @Override
            public String getPresentationHeader() {
                return null;
            }

            @Override
            public String getPresentationFooter() {
                return null;
            }

            // HTMLLayoutBase defines this abstract method; we simply delegate to
            // the standard default converter map provided by ConverterUtil.
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                return ConverterUtil.defaultConverterMap();
            }
        };
        // Provide a (mocked) Context – required for LayoutBase start/stop logic
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // -----------------------------------------------------------------
        // Act – obtain the effective converter map
        // -----------------------------------------------------------------
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // -----------------------------------------------------------------
        // Assert – the map must contain all default converters
        // -----------------------------------------------------------------
        Map<String, String> defaultMap = ConverterUtil.defaultConverterMap();
        assertNotNull("Effective map must not be null", effectiveMap);
        assertTrue("Effective map must contain all default keys",
                effectiveMap.keySet().containsAll(defaultMap.keySet()));

        // Verify that a few known default entries are present
        assertThat(effectiveMap, hasKey("date"));
        assertThat(effectiveMap, hasKey("level"));
        assertThat(effectiveMap, hasKey("thread"));

        // -----------------------------------------------------------------
        // Assert – the returned map must be a defensive copy
        // -----------------------------------------------------------------
        // Add a new entry to the map returned by the method
        effectiveMap.put("myCustomKey", "my.custom.Converter");
        // The default map must remain unchanged
        assertFalse("Default map must not be polluted by modifications to the returned map",
                defaultMap.containsKey("myCustomKey"));
        // The layout's internal map (if any) must also stay unchanged; we verify by calling again
        Map<String, String> secondCallMap = layout.getEffectiveConverterMap();
        assertFalse("Subsequent calls must not see the temporary entry added to a previous map",
                secondCallMap.containsKey("myCustomKey"));
    }
}
