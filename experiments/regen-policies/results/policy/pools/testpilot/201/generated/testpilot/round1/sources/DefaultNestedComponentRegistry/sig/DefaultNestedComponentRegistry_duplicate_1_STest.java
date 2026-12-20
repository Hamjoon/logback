package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class DefaultNestedComponentRegistry_duplicate_1_STest {

    @Test
    public void testDuplicate() {
        // -----------------------------------------------------------------
        // 1) Normal merge – distinct component names are copied correctly.
        // -----------------------------------------------------------------
        DefaultNestedComponentRegistry registry1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry registry2 = new DefaultNestedComponentRegistry();

        // register distinct components in each registry
        registry1.register("first", String.class);
        registry2.register("second", Integer.class);

        // duplicate should merge without throwing
        registry1.duplicate(registry2);

        // verify that both components are present after the merge
        assertEquals(String.class, registry1.getComponentClass("first"));
        assertEquals(Integer.class, registry1.getComponentClass("second"));

        // -----------------------------------------------------------------
        // 2) Conflict merge – same component name with different classes.
        //    duplicate should raise IllegalStateException.
        // -----------------------------------------------------------------
        DefaultNestedComponentRegistry registryA = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry registryB = new DefaultNestedComponentRegistry();

        registryA.register("conflict", String.class);
        registryB.register("conflict", Integer.class);

        try {
            registryA.duplicate(registryB);
            fail("Expected IllegalStateException due to duplicate component with different class");
        } catch (IllegalStateException e) {
            // Expected path – the exception message should contain the offending name.
            assertThat(e.getMessage(), Matchers.containsString("conflict"));
        }
    }
}
