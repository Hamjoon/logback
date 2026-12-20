package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;

/**
 * Tests for {@link PatternLayoutBase#getEffectiveConverterMap()}.
 */
public class PatternLayoutBase_getEffectiveConverterMap_1_STest {

    /**
     * Verifies that the effective converter map contains the default converters,
     * that a converter can be retrieved and instantiated, and that a user‑added
     * converter overrides the default entry.
     */
    @Test
    public void testGetEffectiveConverterMap() {
        // -----------------------------------------------------------------
        // Arrange – create a concrete PatternLayoutBase instance and a mock
        // Context (required for internal status handling).
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Concrete subclass – we only need the generic type parameter.
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not used in this test
            }
        };
        layout.setContext(mockContext);

        // -----------------------------------------------------------------
        // Act – obtain the effective converter map before any customisation.
        // -----------------------------------------------------------------
        Map<String, Supplier<DynamicConverter>> effectiveMap = layout.getEffectiveConverterMap();

        // -----------------------------------------------------------------
        // Assert – the map must be non‑null, contain a known default key
        // (e.g., "msg") and the supplier must produce a non‑null converter.
        // -----------------------------------------------------------------
        assertNotNull("Effective converter map must not be null", effectiveMap);
        assertThat("Effective map should contain the default 'msg' key",
                effectiveMap.keySet(), hasItem("msg"));

        Supplier<DynamicConverter> msgSupplier = effectiveMap.get("msg");
        assertNotNull("Supplier for 'msg' must not be null", msgSupplier);
        DynamicConverter msgConverter = msgSupplier.get();
        assertNotNull("Converter instance for 'msg' must not be null", msgConverter);

        // -----------------------------------------------------------------
        // Act – add a custom converter that overrides the default "msg"
        // entry and retrieve the map again.
        // -----------------------------------------------------------------
        layout.addConverter("msg", MyCustomConverter.class);
        Map<String, Supplier<DynamicConverter>> overriddenMap = layout.getEffectiveConverterMap();

        // -----------------------------------------------------------------
        // Assert – the supplier for "msg" now returns an instance of the
        // custom converter.
        // -----------------------------------------------------------------
        Supplier<DynamicConverter> overriddenSupplier = overriddenMap.get("msg");
        assertNotNull("Overridden supplier for 'msg' must not be null", overriddenSupplier);
        DynamicConverter overriddenConverter = overriddenSupplier.get();
        assertTrue("Overridden converter should be an instance of MyCustomConverter",
                overriddenConverter instanceof MyCustomConverter);
    }

    /**
     * Simple custom converter used to verify that user‑added converters
     * replace the default ones.
     */
    public static class MyCustomConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "custom";
        }
    }
}
