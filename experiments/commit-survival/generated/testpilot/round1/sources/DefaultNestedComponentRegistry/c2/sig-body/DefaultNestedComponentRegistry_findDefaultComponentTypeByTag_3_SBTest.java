package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

public class DefaultNestedComponentRegistry_findDefaultComponentTypeByTag_3_SBTest {

    @Test
    public void testFindDefaultComponentTypeByTag() {
        // Arrange: create a fresh registry and register a known tag
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.addDefaultComponent("myTag", ArrayList.class);

        // Act & Assert: known tag returns the canonical class name
        String canonicalName = registry.findDefaultComponentTypeByTag("myTag");
        assertEquals(ArrayList.class.getCanonicalName(), canonicalName);

        // Act & Assert: unknown tag returns null
        assertNull(registry.findDefaultComponentTypeByTag("unknownTag"));
    }
}
