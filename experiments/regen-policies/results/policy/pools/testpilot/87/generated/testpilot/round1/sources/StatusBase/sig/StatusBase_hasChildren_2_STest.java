package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_hasChildren_2_STest {

    @Test
    public void testHasChildren() {
        // Create a concrete instance of the abstract StatusBase
        StatusBase parent = new StatusBase() {
            @Override
            public String getOrigin() {
                return "parent";
            }
        };

        // Initially there should be no children
        assertFalse("Parent should have no children initially", parent.hasChildren());

        // Create a child status
        StatusBase child = new StatusBase() {
            @Override
            public String getOrigin() {
                return "child";
            }
        };

        // Add the child to the parent
        parent.add(child);

        // Now hasChildren() must return true
        assertTrue("Parent should report having children after add()", parent.hasChildren());
    }
}
