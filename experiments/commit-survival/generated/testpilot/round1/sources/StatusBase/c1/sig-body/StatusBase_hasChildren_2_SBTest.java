package ch.qos.logback.core.status;

import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_hasChildren_2_SBTest {

    @Test
    public void testHasChildren() {
        // Create a parent status (concrete subclass of StatusBase)
        StatusBase parent = new InfoStatus("parent", this);

        // Initially there are no children
        assertFalse("Parent should have no children initially", parent.hasChildren());

        // Add a child status
        StatusBase child = new InfoStatus("child", this);
        parent.add(child);

        // Now the parent should report having children
        assertTrue("Parent should have children after adding one", parent.hasChildren());

        // Add another child to ensure the flag stays true
        StatusBase anotherChild = new InfoStatus("another child", this);
        parent.add(anotherChild);
        assertTrue("Parent should still have children after adding a second child", parent.hasChildren());
    }
}
