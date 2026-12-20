package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_add_1_STest {

    @Test
    public void testAdd() {
        // Create concrete instances of the abstract StatusBase class using the required constructor
        StatusBase parent = new StatusBase(StatusBase.INFO, "parent", null) {};
        StatusBase child  = new StatusBase(StatusBase.INFO, "child",  null) {};

        // Initially the parent should have no children
        assertTrue("Parent should start with an empty children list", parent.getChildren().isEmpty());

        // Add a non‑null child
        parent.add(child);

        // The child must be stored in the parent's children list
        assertEquals("Parent should contain exactly one child after add", 1, parent.getChildren().size());
        assertSame("The stored child should be the same instance that was added", child, parent.getChildren().get(0));

        // The child's origin must be set to the parent
        assertSame("Child's origin should be the parent after add", parent, child.getOrigin());

        // Adding a null child must not modify the children list
        parent.add(null);
        assertEquals("Adding null must not change the number of children", 1, parent.getChildren().size());
    }
}
