package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@code add(Class<?>, String, Class<?>)} method of
 * {@link DefaultNestedComponentRegistry}.
 *
 * The method stores the component class in two internal maps:
 * <ul>
 *   <li>{@code defaultComponentMap} keyed by a {@code HostClassAndPropertyDouble}
 *       that lower‑cases the property name.</li>
 *   <li>{@code tagToClassMap} keyed by the original property name (case‑sensitive).</li>
 * </ul>
 * This test uses reflection to inspect those private maps and verifies that the
 * entries are created as expected.
 */
public class DefaultNestedComponentRegistry_add_2_SBTest {

    @Test
    public void testAdd() throws Exception {
        // Arrange
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        Class<?> hostClass = String.class;
        String propertyName = "MyTag";
        Class<?> componentClass = Integer.class;

        // Act
        registry.add(hostClass, propertyName, componentClass);

        // --------------------------------------------------------------------
        // Verify defaultComponentMap (key uses lower‑cased property name)
        // --------------------------------------------------------------------
        Field defaultMapField = DefaultNestedComponentRegistry.class
                .getDeclaredField("defaultComponentMap");
        defaultMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Class<?>> defaultMap = (Map<Object, Class<?>>) defaultMapField.get(registry);
        assertEquals("defaultComponentMap should contain exactly one entry", 1, defaultMap.size());

        // Build the expected key: HostClassAndPropertyDouble(hostClass, propertyName.toLowerCase())
        Class<?> keyClass = Class.forName(
                "ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry$HostClassAndPropertyDouble");
        Constructor<?> keyCtor = keyClass.getDeclaredConstructor(Class.class, String.class);
        keyCtor.setAccessible(true);
        Object expectedKey = keyCtor.newInstance(hostClass, propertyName.toLowerCase());

        assertTrue("defaultComponentMap should contain the expected key",
                defaultMap.containsKey(expectedKey));
        assertEquals("defaultComponentMap should map the key to the component class",
                componentClass, defaultMap.get(expectedKey));

        // --------------------------------------------------------------------
        // Verify tagToClassMap (key is the original property name)
        // --------------------------------------------------------------------
        Field tagMapField = DefaultNestedComponentRegistry.class
                .getDeclaredField("tagToClassMap");
        tagMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> tagMap = (Map<String, Class<?>>) tagMapField.get(registry);
        assertEquals("tagToClassMap should contain exactly one entry", 1, tagMap.size());
        assertTrue("tagToClassMap should contain the original property name as key",
                tagMap.containsKey(propertyName));
        assertEquals("tagToClassMap should map the property name to the component class",
                componentClass, tagMap.get(propertyName));
    }
}
