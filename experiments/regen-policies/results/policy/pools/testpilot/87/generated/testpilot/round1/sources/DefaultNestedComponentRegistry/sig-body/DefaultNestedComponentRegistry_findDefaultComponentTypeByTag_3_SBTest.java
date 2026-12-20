package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

public class DefaultNestedComponentRegistry_findDefaultComponentTypeByTag_3_SBTest {

    @Test
    public void testFindDefaultComponentTypeByTag() throws Exception {
        // Arrange: create a registry and inject a known tag -> class mapping via reflection
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        Field mapField = DefaultNestedComponentRegistry.class.getDeclaredField("tagToClassMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> tagToClassMap = (Map<String, Class<?>>) mapField.get(registry);
        tagToClassMap.put("myTag", java.lang.Integer.class);

        // Act & Assert: known tag returns the canonical name of the class
        String found = registry.findDefaultComponentTypeByTag("myTag");
        assertEquals(java.lang.Integer.class.getCanonicalName(), found);

        // Act & Assert: unknown tag returns null
        assertNull(registry.findDefaultComponentTypeByTag("unknownTag"));
    }
}
