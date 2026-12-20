package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class DefaultNestedComponentRegistry_findDefaultComponentTypeByTag_3_STest {

    @Test
    public void testFindDefaultComponentTypeByTag() {
        // Create a fresh registry instance (the constructor registers the default mappings)
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Known tag – should return a non‑null component type containing the word "Appender"
        String appenderType = registry.findDefaultComponentTypeByTag("appender");
        assertNotNull("Default component type for tag 'appender' should not be null", appenderType);
        assertThat(appenderType, Matchers.containsString("Appender"));

        // Unknown tag – should return null
        String unknown = registry.findDefaultComponentTypeByTag("nonexistentTag");
        assertNull("Default component type for an unknown tag should be null", unknown);
    }
}
