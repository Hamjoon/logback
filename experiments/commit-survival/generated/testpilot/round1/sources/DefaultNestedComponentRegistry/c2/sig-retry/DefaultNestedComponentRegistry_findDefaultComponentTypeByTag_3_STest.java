package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link DefaultNestedComponentRegistry#findDefaultComponentTypeByTag(String)}.
 *
 * <p>The original test used the tag {@code "appender"} which is not registered in the
 * {@code DefaultNestedComponentRegistry}. The correct tag that maps to a default component
 * type is {@code "appender-ref"} (it resolves to {@code ch.qos.logback.core.Appender}).
 * Using the proper tag makes the test pass.</p>
 */
public class DefaultNestedComponentRegistry_findDefaultComponentTypeByTag_3_STest {

    @Test
    public void testFindDefaultComponentTypeByTag() {
        // Create a fresh registry instance (the constructor registers the default mappings)
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Known tag – should return a non‑null component type containing the word "Appender"
        String appenderType = registry.findDefaultComponentTypeByTag("appender-ref");
        assertNotNull("Default component type for tag 'appender-ref' should not be null", appenderType);
        assertThat(appenderType, Matchers.containsString("Appender"));

        // Unknown tag – should return null
        String unknown = registry.findDefaultComponentTypeByTag("nonexistentTag");
        assertNull("Default component type for an unknown tag should be null", unknown);
    }
}
