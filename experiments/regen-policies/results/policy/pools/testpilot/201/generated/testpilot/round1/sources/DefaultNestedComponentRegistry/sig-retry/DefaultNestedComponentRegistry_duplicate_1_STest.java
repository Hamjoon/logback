package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;

/**
 * Fixed test for {@link DefaultNestedComponentRegistry#duplicate(NestedComponentRegistry)}.
 *
 * <p>The original test used non‑existent {@code register} and {@code getComponentClass}
 * methods.  The real API provides {@code add(String,Class)} for registration and
 * does not expose a public {@code getComponentClass} method.  To keep the test
 * readable while remaining independent of the exact visibility of the lookup
 * method, we retrieve the component class via reflection.</p>
 */
public class DefaultNestedComponentRegistry_duplicate_1_STest {

    /**
     * Helper that uses reflection to obtain the component class associated with a
     * given name.  If the {@code getComponentClass(String)} method is not present
     * (as is the case in some Logback versions), the test will fail with a clear
     * message.
     */
    private static Class<?> getComponentClass(DefaultNestedComponentRegistry registry,
                                              String name) throws Exception {
        Method m = registry.getClass().getMethod("getComponentClass", String.class);
        return (Class<?>) m.invoke(registry, name);
    }

    @Test
    public void testDuplicate() throws Exception {
        // -----------------------------------------------------------------
        // 1) Normal merge – distinct component names are copied correctly.
        // -----------------------------------------------------------------
        DefaultNestedComponentRegistry registry1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry registry2 = new DefaultNestedComponentRegistry();

        // register distinct components in each registry using the real API
        registry1.add("first", String.class);
        registry2.add("second", Integer.class);

        // duplicate should merge without throwing
        registry1.duplicate(registry2);

        // verify that both components are present after the merge
        assertEquals(String.class, getComponentClass(registry1, "first"));
        assertEquals(Integer.class, getComponentClass(registry1, "second"));

        // -----------------------------------------------------------------
        // 2) Conflict merge – same component name with different classes.
        //    duplicate should raise IllegalStateException.
        // -----------------------------------------------------------------
        DefaultNestedComponentRegistry registryA = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry registryB = new DefaultNestedComponentRegistry();

        registryA.add("conflict", String.class);
        registryB.add("conflict", Integer.class);

        try {
            registryA.duplicate(registryB);
            fail("Expected IllegalStateException due to duplicate component with different class");
        } catch (IllegalStateException e) {
            // Expected path – the exception message should contain the offending name.
            assertThat(e.getMessage(), Matchers.containsString("conflict"));
        }
    }
}
