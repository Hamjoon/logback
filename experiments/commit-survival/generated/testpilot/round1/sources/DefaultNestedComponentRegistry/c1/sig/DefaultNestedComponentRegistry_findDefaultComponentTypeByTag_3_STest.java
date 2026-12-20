package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DefaultNestedComponentRegistry#findDefaultComponentTypeByTag(String)}.
 */
public class DefaultNestedComponentRegistry_findDefaultComponentTypeByTag_3_STest {

    @Test
    public void testFindDefaultComponentTypeByTag() {
        // Arrange: create a fresh registry instance.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Act & Assert: known tag – should return a non‑null fully‑qualified class name.
        String appenderClass = registry.findDefaultComponentTypeByTag("appender");
        assertThat("Default component type for tag 'appender' should be present",
                appenderClass, Matchers.notNullValue());
        // The returned class name should contain the word "Appender".
        assertThat(appenderClass, Matchers.containsString("Appender"));

        // Act & Assert: another known tag – e.g., "encoder".
        String encoderClass = registry.findDefaultComponentTypeByTag("encoder");
        assertThat("Default component type for tag 'encoder' should be present",
                encoderClass, Matchers.notNullValue());
        assertThat(encoderClass, Matchers.containsString("Encoder"));

        // Act & Assert: unknown tag – should return null.
        assertNull("Unknown tag should yield null", registry.findDefaultComponentTypeByTag("nonexistentTag"));
    }
}
