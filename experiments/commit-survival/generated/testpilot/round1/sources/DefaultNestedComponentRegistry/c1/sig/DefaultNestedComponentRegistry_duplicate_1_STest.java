package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class DefaultNestedComponentRegistry_duplicate_1_STest {

    @Test
    public void testDuplicate() {
        // --------------------------------------------------------------------
        // Normal merge – no overlapping keys
        // --------------------------------------------------------------------
        DefaultNestedComponentRegistry reg1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry reg2 = new DefaultNestedComponentRegistry();

        reg1.register("foo", String.class);
        reg2.register("bar", Integer.class);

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

        reg3.register("conflict", String.class);
        reg4.register("conflict", Integer.class);

        try {
            reg3.duplicate(reg4);
            fail("Expected IllegalStateException due to duplicate component with different class");
        } catch (IllegalStateException e) {
            // The exception message should mention the conflicting key
            assertThat(e.getMessage(), Matchers.containsString("conflict"));
        }
    }
}
