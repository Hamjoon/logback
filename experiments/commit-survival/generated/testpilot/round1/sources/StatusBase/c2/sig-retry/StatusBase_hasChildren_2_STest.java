package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_hasChildren_2_STest {

    @Test
    public void testHasChildren() {
        // Create concrete instances of the abstract StatusBase via anonymous subclasses,
        // using the protected constructors that require level, message and origin.
        StatusBase parent = new StatusBase(StatusBase.INFO, "parent", null) {};

        // Initially there are no children
        assertFalse("Parent should have no children initially", parent.hasChildren());

        // Add a child status
        StatusBase child = new StatusBase(StatusBase.INFO, "child", null) {};
        parent.add(child);

        // After adding a child, hasChildren() must return true
        assertTrue("Parent should report having children after one is added", parent.hasChildren());

        // Add another child to ensure the method remains true
        StatusBase anotherChild = new StatusBase(StatusBase.INFO, "another child", null) {};
        parent.add(anotherChild);
        assertTrue("Parent should still report having children after multiple additions", parent.hasChildren());
    }
}
