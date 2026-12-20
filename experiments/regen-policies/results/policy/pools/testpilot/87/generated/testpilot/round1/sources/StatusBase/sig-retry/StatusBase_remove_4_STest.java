package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusBase#remove(Status)}.
 */
public class StatusBase_remove_4_STest {

    @Test
    public void testRemove() {
        // Create a concrete instance of the abstract StatusBase via an anonymous subclass
        StatusBase parent = new StatusBase() {};

        // Mock a child status and add it to the parent
        Status child = Mockito.mock(Status.class);
        parent.add(child); // add returns void

        // Verify that the child was actually added
        assertTrue("Child status should be present after add()", parent.getChildrenList().contains(child));

        // Removing the previously added child should succeed and return true
        assertTrue("Removing an existing child should return true", parent.remove(child));

        // The child has been removed, so a second removal attempt must return false
        assertFalse("Removing the same child again should return false", parent.remove(child));

        // Removing a status that was never added must also return false
        Status neverAdded = Mockito.mock(Status.class);
        assertFalse("Removing a never‑added status should return false", parent.remove(neverAdded));
    }
}
