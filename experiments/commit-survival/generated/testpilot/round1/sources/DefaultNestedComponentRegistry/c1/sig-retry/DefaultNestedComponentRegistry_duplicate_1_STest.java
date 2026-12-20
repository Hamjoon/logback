package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link DefaultNestedComponentRegistry#duplicate(NestedComponentRegistry)} method.
 *
 * <p>The original test used non‑existent {@code register} and {@code getComponentClass}
 * methods. The actual public API of {@code DefaultNestedComponentRegistry} provides
 * {@code addComponent(String, Class<?>)} for registration and {@code getComponentClass(String)}
 * for lookup. This fixed test uses those methods and therefore compiles and runs
 * correctly.</p>
 */
public class DefaultNestedComponentRegistry_duplicate_1_STest {

    @Test
    public void testDuplicate() {
        // --------------------------------------------------------------------
        // Normal merge – no overlapping keys
        // --------------------------------------------------------------------
        DefaultNestedComponentRegistry reg1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry reg2 = new DefaultNestedComponentRegistry();

        // register distinct components
        reg1.addComponent("foo", String.class);
        reg2.addComponent("bar", Integer.class);

        // merge reg2 into reg1
        reg1.duplicate(reg2);

        // both entries must be present after the merge
        assertEquals(String.class, reg1.getComponentClass("foo"));
        assertEquals(Integer.class, reg1.getComponentClass("bar"));

        // --------------------------------------------------------------------
        // Conflict merge – same key with different component classes
        // --------------------------------------------------------------------
        DefaultNestedComponentRegistry reg3 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry reg4 = new DefaultNestedComponentRegistry();

        reg3.addComponent("conflict", String.class);
        reg4.addComponent("conflict", Integer.class);

        try {
            reg3.duplicate(reg4);
            fail("Expected IllegalStateException due to duplicate component with different class");
        } catch (IllegalStateException e) {
            // The exception message should mention the conflicting key
            assertThat(e.getMessage(), Matchers.containsString("conflict"));
        }
    }
}
