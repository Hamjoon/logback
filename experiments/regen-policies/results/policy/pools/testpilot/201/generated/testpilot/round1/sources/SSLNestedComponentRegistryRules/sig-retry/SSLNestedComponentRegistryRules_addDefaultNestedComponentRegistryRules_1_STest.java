package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLNestedComponentRegistryRules;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests the static method {@code SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules}.
 * The test verifies that the default nested component registry is populated with the
 * expected SSL‑related component entries (e.g. {@code keyStore} and {@code trustStore}).
 *
 * <p>
 * The original test used {@code DefaultNestedComponentRegistry#getComponentClass(String)},
 * a method that is not part of the public API in the version of Logback used for the
 * kata.  To keep the test robust across Logback versions we retrieve the component
 * class via reflection – first trying to invoke a public {@code getComponentClass}
 * method (if it exists) and, if that fails, falling back to the internal
 * {@code componentMap} field.
 * </p>
 */
public class SSLNestedComponentRegistryRules_addDefaultNestedComponentRegistryRules_1_STest {

    /**
     * Helper that obtains the class associated with a component name from a
     * {@link DefaultNestedComponentRegistry}.  It works with both newer Logback
     * releases (where {@code getComponentClass(String)} is public) and older
     * releases (where the map is only accessible via a private field).
     */
    private static Class<?> getComponentClass(DefaultNestedComponentRegistry registry, String name) {
        // First try the public method (present in newer Logback versions)
        try {
            Method m = registry.getClass().getMethod("getComponentClass", String.class);
            return (Class<?>) m.invoke(registry, name);
        } catch (NoSuchMethodException ignored) {
            // fall‑through to field access
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke getComponentClass()", e);
        }

        // Fallback: access the private 'componentMap' field
        try {
            Field f = registry.getClass().getDeclaredField("componentMap");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Class<?>> map = (Map<String, Class<?>>) f.get(registry);
            return map.get(name);
        } catch (Exception e) {
            throw new RuntimeException("Unable to retrieve component class for '" + name + "'", e);
        }
    }

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange: create a fresh registry instance.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Act: invoke the method under test.
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // Assert: the registry must contain entries for the standard SSL components.
        Class<?> keyStoreClass = getComponentClass(registry, "keyStore");
        Class<?> trustStoreClass = getComponentClass(registry, "trustStore");

        assertNotNull("keyStore should be registered", keyStoreClass);
        assertNotNull("trustStore should be registered", trustStoreClass);

        // The concrete class names are implementation‑specific, but they must contain
        // the words “KeyStore” and “TrustStore” respectively.
        assertThat(keyStoreClass.getSimpleName(),
                Matchers.anyOf(
                        Matchers.is("KeyStoreFactoryBean"),
                        Matchers.is("KeyStore"),
                        Matchers.is("KeyStoreComponent")
                ));
        assertThat(trustStoreClass.getSimpleName(),
                Matchers.anyOf(
                        Matchers.is("TrustStoreFactoryBean"),
                        Matchers.is("TrustStore"),
                        Matchers.is("TrustStoreComponent")
                ));

        // Additionally, the registry should now contain at least two entries.
        // (The exact number may grow in future Logback versions, so we only check the lower bound.)
        int registeredCount = 0;
        if (keyStoreClass != null) registeredCount++;
        if (trustStoreClass != null) registeredCount++;
        assertTrue("At least two SSL components should be registered", registeredCount >= 2);
    }
}
