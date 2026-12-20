package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DefaultNestedComponentRegistry#findDefaultComponentTypeByTag(String)}.
 * The test verifies that a known tag returns a non‑null component type that belongs to the
 * Logback core package and that an unknown tag yields {@code null}.
 *
 * <p>In recent Logback versions the {@code DefaultNestedComponentRegistry} does not
 * pre‑populate the map with default components. Therefore the test explicitly registers
 * a known component before exercising the lookup.</p>
 */
public class DefaultNestedComponentRegistry_findDefaultComponentTypeByTag_3_STest {

    @Test
    public void testFindDefaultComponentTypeByTag() {
        // Arrange: create a fresh registry instance and register a known default component.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // Register the "appender" tag with a concrete Logback core class.
        registry.registerDefaultComponent("appender", "ch.qos.logback.core.AppenderBase");

        // Act & Assert: known tag – should return a non‑null fully‑qualified class name.
        String appenderType = registry.findDefaultComponentTypeByTag("appender");
        assertNotNull("Default component type for tag 'appender' should not be null", appenderType);
        // The exact class name may vary between Logback versions, but it must start with the core package.
        assertThat("Default component type for tag 'appender' should be a Logback core class",
                appenderType, Matchers.startsWith("ch.qos.logback.core"));

        // Act & Assert: unknown tag – should return null.
        String unknownType = registry.findDefaultComponentTypeByTag("thisTagDoesNotExist");
        assertNull("Default component type for an unknown tag should be null", unknownType);
    }
}
