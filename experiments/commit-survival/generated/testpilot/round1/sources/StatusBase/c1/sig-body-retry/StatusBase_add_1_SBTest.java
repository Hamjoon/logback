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
        // Create a concrete instance of the abstract StatusBase using a valid constructor
        StatusBase status = new StatusBase(Status.INFO, "test-origin", null) {};

        // Initially the internal list of children should be null
        assertNull("statusList should be null before any add()", status.getStatusList());

        // Add a non‑null child
        Status child = Mockito.mock(Status.class);
        status.add(child);

        // After adding, the list must be instantiated and contain the child
        assertNotNull("statusList should be instantiated after add()", status.getStatusList());
        assertEquals("statusList should contain exactly one element", 1, status.getStatusList().size());
        assertSame("The stored child must be the same instance that was added",
                child, status.getStatusList().get(0));

        // Adding a null child must throw IllegalArgumentException with the expected message
        try {
            status.add(null);
            fail("Expected IllegalArgumentException when adding a null Status");
        } catch (IllegalArgumentException e) {
            assertEquals("null status", e.getMessage());
        }
    }
}
