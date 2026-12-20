package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests for {@link PatternLayoutBase#getInstanceConverterMap()}.
 */
public class PatternLayoutBase_getInstanceConverterMap_9_SBTest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase} required for testing.
     * The {@code getConverter} method is not used in this test, so it simply returns {@code null}.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public Converter<Object> getConverter(String name) {
            // No real conversion needed for this test.
            return null;
        }
    }

    @Test
    public void testGetInstanceConverterMap() {
        // Use the concrete test subclass instead of the abstract class.
        PatternLayoutBase<Object> layout = new TestPatternLayout();

        // The map should never be null.
        Map<String, String> map = layout.getInstanceConverterMap();
        assertNotNull("Instance converter map must not be null", map);

        // Initially the map should be empty.
        assertTrue("Instance converter map should be empty initially", map.isEmpty());

        // Add a custom converter entry.
        String key = "myKey";
        String value = "com.example.MyConverter";
        map.put(key, value);

        // The same map instance should be returned on subsequent calls.
        Map<String, String> mapAgain = layout.getInstanceConverterMap();
        assertSame("Subsequent calls must return the same map instance", map, mapAgain);

        // The entry we added must be present.
        assertTrue("Map should contain the added key", mapAgain.containsKey(key));
        assertEquals("Map should contain the correct value for the added key", value, mapAgain.get(key));

        // Verify that the map size reflects the addition.
        assertEquals("Map size should be 1 after adding one entry", 1, mapAgain.size());
    }
}
