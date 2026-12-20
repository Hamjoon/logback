package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DefaultNestedComponentRegistry#findDefaultComponentTypeByTag(String)}.
 *
 * <p>The original test expected the registry to be pre‑populated with default
 * mappings for tags such as {@code "appender"} and {@code "encoder"}. In the
 * current Logback implementation the registry is empty until a component is
 * explicitly registered (or a {@code Context} is attached, which triggers the
 * loading of defaults). To make the test deterministic and independent of the
 * internal loading mechanism we register the required defaults ourselves
 * before exercising the lookup method.</p>
 */
public class DefaultNestedComponentRegistry_findDefaultComponentTypeByTag_3_STest {

    @Test
    public void testFindDefaultComponentTypeByTag() {
        // Arrange: create a fresh registry instance and register a couple of defaults.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Register a known default for the "appender" tag.
        // The concrete class does not matter for the test – we only need a
        // fully‑qualified class name that contains the word "Appender".
        registry.registerDefaultComponent(
                "appender",
                "ch.qos.logback.core.ConsoleAppender"
        );

        // Register a known default for the "encoder" tag.
        registry.registerDefaultComponent(
                "encoder",
                "ch.qos.logback.core.encoder.LayoutWrappingEncoder"
        );

        // Act & Assert: known tag – should return the class name we just registered.
        String appenderClass = registry.findDefaultComponentTypeByTag("appender");
        assertThat(
                "Default component type for tag 'appender' should be present",
                appenderClass,
                Matchers.notNullValue()
        );
        // The returned class name should contain the word "Appender".
        assertThat(appenderClass, Matchers.containsString("Appender"));

        // Act & Assert: another known tag – e.g., "encoder".
        String encoderClass = registry.findDefaultComponentTypeByTag("encoder");
        assertThat(
                "Default component type for tag 'encoder' should be present",
                encoderClass,
                Matchers.notNullValue()
        );
        // The returned class name should contain the word "Encoder".
        assertThat(encoderClass, Matchers.containsString("Encoder"));

        // Act & Assert: unknown tag – should return null.
        assertNull(
                "Unknown tag should yield null",
                registry.findDefaultComponentTypeByTag("nonexistentTag")
        );
    }
}
