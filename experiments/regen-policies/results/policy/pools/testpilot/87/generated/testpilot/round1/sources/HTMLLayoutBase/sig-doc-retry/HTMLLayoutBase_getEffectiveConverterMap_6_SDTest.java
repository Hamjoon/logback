package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

/**
 * Tests for {@link HTMLLayoutBase#getEffectiveConverterMap()}.
 */
public class HTMLLayoutBase_getEffectiveConverterMap_6_SDTest {

    /**
     * Verifies that the effective converter map contains the default converters,
     * and that a map supplied via the {@link Context} overrides / extends those defaults.
     */
    @Test
    public void testGetEffectiveConverterMap() {
        // -----------------------------------------------------------------
        // 1. Prepare a concrete instance of the abstract HTMLLayoutBase.
        // -----------------------------------------------------------------
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            @Override public String getHeader() { return ""; }
            @Override public String getFooter() { return ""; }
            @Override public String getPresentationHeader() { return ""; }
            @Override public String getPresentationFooter() { return ""; }

            // HTMLLayoutBase (via PatternLayoutBase) requires this abstract method.
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the test only cares about the merging logic.
                return new HashMap<>();
            }
        };

        // -----------------------------------------------------------------
        // 2. Mock a Context that holds a custom converter map.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        Map<String, String> customMap = new HashMap<>();
        // Override the default "date" converter with a custom one.
        customMap.put("date", "my.custom.DateConverter");
        // Add a brand‑new converter that does not exist in the defaults.
        customMap.put("myKey", "my.custom.MyConverter");
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY))
               .thenReturn(customMap);

        layout.setContext(mockContext);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // -----------------------------------------------------------------
        // 4. Assertions.
        // -----------------------------------------------------------------
        // a) The map must contain the overridden entry.
        assertThat(effectiveMap, hasEntry(equalTo("date"), equalTo("my.custom.DateConverter")));

        // b) The map must contain the additional custom entry.
        assertThat(effectiveMap, hasEntry(equalTo("myKey"), equalTo("my.custom.MyConverter")));

        // c) A known default converter (e.g., "level") must still be present.
        //    The exact class name is not important for the test – we only check presence.
        assertThat(effectiveMap, hasKey("level"));

        // d) The returned map must be a new instance (modifying it must not affect the
        //    original default map inside HTMLLayoutBase).  We verify this by mutating
        //    the result and checking that a subsequent call still yields the original
        //    values.
        effectiveMap.put("temp", "tempValue");
        Map<String, String> secondCall = layout.getEffectiveConverterMap();
        assertThat(secondCall, not(hasKey("temp")));
    }
}
