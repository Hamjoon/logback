package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link DefaultNestedComponentRegistry#duplicate(DefaultNestedComponentRegistry)}.
 *
 * The original test used {@code addComponent} and {@code getComponentClass} which are not
 * part of the public API of {@code DefaultNestedComponentRegistry} in the version used
 * for the kata.  To keep the test focused on the {@code duplicate} behaviour we manipulate
 * the internal component map via reflection.
 */
public class DefaultNestedComponentRegistry_duplicate_1_STest {

    /**
     * Inserts a component into the registry by directly accessing the private
     * {@code componentMap} field.
     */
    private static void putComponent(DefaultNestedComponentRegistry registry,
                                     String name,
                                     Class<?> clazz) throws Exception {
        Field mapField = DefaultNestedComponentRegistry.class.getDeclaredField("componentMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> map = (Map<String, Class<?>>) mapField.get(registry);
        map.put(name, clazz);
    }

    /**
     * Retrieves a component class from the registry by directly accessing the private
     * {@code componentMap} field.
     */
    private static Class<?> getComponent(DefaultNestedComponentRegistry registry,
                                         String name) throws Exception {
        Field mapField = DefaultNestedComponentRegistry.class.getDeclaredField("componentMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> map = (Map<String, Class<?>>) mapField.get(registry);
        return map.get(name);
    }

    @Test
    public void testDuplicate() throws Exception {
        // first registry with two components, one of which will be overridden
        DefaultNestedComponentRegistry registry1 = new DefaultNestedComponentRegistry();
        putComponent(registry1, "first", String.class);
        putComponent(registry1, "common", String.class);

        // second registry with a distinct component and a component that collides with the first registry
        DefaultNestedComponentRegistry registry2 = new DefaultNestedComponentRegistry();
        putComponent(registry2, "second", Integer.class);
        putComponent(registry2, "common", Integer.class);

        // perform the duplicate operation – registry1 should absorb all entries from registry2
        registry1.duplicate(registry2);

        // verify that original entries from registry1 are still present
        assertThat(getComponent(registry1, "first"), Matchers.equalTo(String.class));

        // verify that entries from registry2 have been added
        assertThat(getComponent(registry1, "second"), Matchers.equalTo(Integer.class));

        // verify that the colliding entry has been overwritten by the value from registry2
        assertThat(getComponent(registry1, "common"), Matchers.equalTo(Integer.class));

        // ensure that registry2 itself has not been altered by the duplicate operation
        assertThat(getComponent(registry2, "common"), Matchers.equalTo(Integer.class));
        assertThat(getComponent(registry2, "second"), Matchers.equalTo(Integer.class));
    }
}
