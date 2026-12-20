package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusBase#hasChildren()}.
 */
public class StatusBase_hasChildren_2_SBTest {

    @Test
    public void testHasChildren() {
        // Create a concrete instance of the (non‑abstract) StatusBase via an anonymous subclass.
        StatusBase status = new StatusBase() {};

        // Initially there are no children – the method must return false.
        assertFalse("hasChildren() should return false when no children are present", status.hasChildren());

        // Add a mock child status.
        Status child = Mockito.mock(Status.class);
        status.add(child);

        // After adding a child the method must return true.
        assertTrue("hasChildren() should return true after a child has been added", status.hasChildren());
    }
}
