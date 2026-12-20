package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusBase#hasChildren()}.
 */
public class StatusBase_hasChildren_2_STest {

    @Test
    public void testHasChildren() {
        // Create a concrete instance of the abstract StatusBase using a suitable constructor.
        // The constructor requires a level, a message and an origin object.
        StatusBase statusBase = new StatusBase(0, "test-message", new Object()) {
            // No additional behaviour needed for the test
        };

        // Initially there should be no children
        assertFalse("hasChildren() should return false when no children are present",
                statusBase.hasChildren());

        // Add a mock child status
        Status mockChild = Mockito.mock(Status.class);
        statusBase.add(mockChild);

        // After adding a child, hasChildren() must return true
        assertTrue("hasChildren() should return true after a child has been added",
                statusBase.hasChildren());
    }
}
