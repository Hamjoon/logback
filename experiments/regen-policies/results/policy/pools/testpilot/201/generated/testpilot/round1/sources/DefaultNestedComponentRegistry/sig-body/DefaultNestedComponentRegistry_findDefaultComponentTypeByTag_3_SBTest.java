package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

public class DefaultNestedComponentRegistry_findDefaultComponentTypeByTag_3_SBTest {

    @Test
    public void testFindDefaultComponentTypeByTag() throws Exception {
        // Arrange: create a fresh registry and inject a known mapping via reflection
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        Field mapField = DefaultNestedComponentRegistry.class.getDeclaredField("tagToClassMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> tagToClassMap = (Map<String, Class<?>>) mapField.get(registry);
        tagToClassMap.put("stringTag", String.class);

        // Act & Assert: known tag returns the canonical name of the class
        String found = registry.findDefaultComponentTypeByTag("stringTag");
        assertEquals(String.class.getCanonicalName(), found);

        // Act & Assert: unknown tag returns null
        assertNull(registry.findDefaultComponentTypeByTag("unknownTag"));
    }
}
