package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

/**
 * Tests for {@link SSLNestedComponentRegistryRules#addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry)}.
 *
 * The test verifies that after invoking the static method the registry contains at least one
 * known SSL‑related component (the "ssl" element).  Because {@link DefaultNestedComponentRegistry}
 * does not expose a public lookup method in the version used for the kata, the test inspects
 * the internal component map via reflection.
 */
public class SSLNestedComponentRegistryRules_addDefaultNestedComponentRegistryRules_1_STest {

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange: create a fresh registry instance.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Act: invoke the method under test.
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // Assert: the registry must now know the "ssl" component.
        // The internal map is called "componentMap" in the current Logback version.
        try {
            Field mapField = DefaultNestedComponentRegistry.class.getDeclaredField("componentMap");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Class<?>> componentMap = (Map<String, Class<?>>) mapField.get(registry);
            Class<?> sslComponentClass = componentMap.get("ssl");
            assertNotNull(
                "The registry should contain a mapping for the 'ssl' component after adding defaults.",
                sslComponentClass);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access the internal component map of DefaultNestedComponentRegistry: " + e);
        }
    }
}
