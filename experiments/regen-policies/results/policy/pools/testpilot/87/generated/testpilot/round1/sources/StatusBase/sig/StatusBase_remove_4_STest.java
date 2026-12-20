package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusBase#remove(Status)}.
 */
public class StatusBase_remove_4_STest {

    @Test
    public void testRemove() {
        // Create a concrete StatusBase instance (it is not abstract in logback)
        StatusBase parent = new StatusBase();

        // Mock a child status and add it to the parent
        Status child = Mockito.mock(Status.class);
        assertTrue("Child status should be added successfully", parent.add(child));

        // Removing the previously added child should succeed and return true
        assertTrue("Removing an existing child should return true", parent.remove(child));

        // The child has been removed, so a second removal attempt must return false
        assertFalse("Removing the same child again should return false", parent.remove(child));

        // Removing a status that was never added must also return false
        Status neverAdded = Mockito.mock(Status.class);
        assertFalse("Removing a never‑added status should return false", parent.remove(neverAdded));
    }
}
