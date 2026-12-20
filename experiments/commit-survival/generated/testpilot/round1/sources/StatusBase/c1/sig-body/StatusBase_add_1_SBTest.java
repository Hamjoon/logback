package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusBase#add(Status)}.
 */
public class StatusBase_add_1_SBTest {

    @Test
    public void testAdd() {
        // Create a concrete instance of the abstract StatusBase
        StatusBase status = new StatusBase() {};

        // Initially the children list should be null
        assertNull("childrenList should be null before any add()", status.getChildrenList());

        // Add a non‑null child
        Status child = Mockito.mock(Status.class);
        status.add(child);

        // After adding, the list must be instantiated and contain the child
        assertNotNull("childrenList should be instantiated after add()", status.getChildrenList());
        assertEquals("childrenList should contain exactly one element", 1, status.getChildrenList().size());
        assertSame("The stored child must be the same instance that was added", child, status.getChildrenList().get(0));

        // Adding a null child must throw NullPointerException with the expected message
        try {
            status.add(null);
            fail("Expected NullPointerException when adding a null Status");
        } catch (NullPointerException e) {
            assertEquals("Null values are not valid Status.", e.getMessage());
        }
    }
}
