package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_findDefaultComponentTypeByTag_3_STest {

    @Test
    public void testFindDefaultComponentTypeByTag() {
        // Arrange
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Act – look up a known tag
        String appenderType = registry.findDefaultComponentTypeByTag("appender");

        // Assert – the known tag must resolve to a non‑null component type
        assertNotNull("The default component type for tag \"appender\" should not be null", appenderType);
        // The exact class name may differ between Logback versions, so we only verify that it
        // refers to an Appender implementation.
        assertTrue("The resolved type should contain \"Appender\"",
                appenderType.contains("Appender"));

        // Act – look up an unknown tag
        String unknownType = registry.findDefaultComponentTypeByTag("nonexistent-tag");

        // Assert – unknown tags must return null
        assertNull("Unknown tags should resolve to null", unknownType);
    }
}
