package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_hasChildren_2_STest {

    @Test
    public void testHasChildren() {
        // Create a concrete instance of the abstract StatusBase via an anonymous subclass
        StatusBase parent = new StatusBase() {};

        // Initially there are no children
        assertFalse("Parent should have no children initially", parent.hasChildren());

        // Add a child status
        StatusBase child = new StatusBase() {};
        parent.add(child);

        // After adding a child, hasChildren() must return true
        assertTrue("Parent should report having children after one is added", parent.hasChildren());

        // Add another child to ensure the method remains true
        StatusBase anotherChild = new StatusBase() {};
        parent.add(anotherChild);
        assertTrue("Parent should still report having children after multiple additions", parent.hasChildren());
    }
}
