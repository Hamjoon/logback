package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.status.Status; // concrete implementation of StatusBase

public class StatusBase_hasChildren_2_SBTest {

    @Test
    public void testHasChildren() {
        // Create a parent StatusBase with no children.
        StatusBase parent = new Status();
        assertFalse("Parent should have no children initially", parent.hasChildren());

        // Add a first child and verify that hasChildren() becomes true.
        StatusBase child1 = new Status();
        parent.add(child1);
        assertTrue("Parent should report having children after one is added", parent.hasChildren());

        // Add a second child and verify that hasChildren() remains true.
        StatusBase child2 = new Status();
        parent.add(child2);
        assertTrue("Parent should still report having children after a second is added", parent.hasChildren());
    }
}
