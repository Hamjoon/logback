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
        // Create a concrete instance of StatusBase using the required constructor.
        // The level, message and origin values are arbitrary for this test.
        StatusBase status = new StatusBase(StatusBase.INFO, "test message", this) {};

        // Initially there are no children.
        assertFalse("StatusBase should report no children initially", status.hasChildren());

        // Add a mocked child status.
        Status child = Mockito.mock(Status.class);
        status.add(child);

        // After adding a child, hasChildren() must return true.
        assertTrue("StatusBase should report having children after add()", status.hasChildren());
    }
}
