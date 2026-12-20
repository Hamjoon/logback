package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_hasChildren_2_STest {

    @Test
    public void testHasChildren() {
        // Create a concrete instance of StatusBase using the appropriate constructor
        StatusBase parent = new StatusBase(0, "parent message", "parent") {
            // No additional behaviour required for the test
        };

        // Initially there should be no children
        assertFalse("Parent should have no children initially", parent.hasChildren());

        // Create a child status using the same constructor pattern
        StatusBase child = new StatusBase(0, "child message", "child") {
            // No additional behaviour required for the test
        };

        // Add the child to the parent
        parent.add(child);

        // Now hasChildren() must return true
        assertTrue("Parent should report having children after add()", parent.hasChildren());
    }
}
