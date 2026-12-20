package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_hasChildren_2_SBTest {

    @Test
    public void testHasChildren() {
        // Create a concrete Status instance – initially it has no children.
        Status parent = new Status(Status.Level.INFO, "parent");
        assertFalse("Initially hasChildren() should return false when children list is null",
                parent.hasChildren());

        // Add a child status and verify that hasChildren() becomes true.
        Status child1 = new Status(Status.Level.INFO, "child1");
        parent.add(child1);
        assertTrue("hasChildren() should return true after adding one child",
                parent.hasChildren());

        // Add another child and verify that the result stays true.
        Status child2 = new Status(Status.Level.INFO, "child2");
        parent.add(child2);
        assertTrue("hasChildren() should remain true after adding additional children",
                parent.hasChildren());
    }
}
