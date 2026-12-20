package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_findDefaultComponentTypeByTag_3_STest {

    @Test
    public void testFindDefaultComponentTypeByTag() {
        // Arrange
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Act & Assert – known tag should return the registered default component type
        String appenderType = registry.findDefaultComponentTypeByTag("appender");
        assertEquals("ch.qos.logback.core.Appender", appenderType);

        // Act & Assert – unknown tag should return null
        String unknownType = registry.findDefaultComponentTypeByTag("nonexistent-tag");
        assertNull(unknownType);
    }
}
