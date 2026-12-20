package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusBase#hasChildren()}.
 */
public class StatusBase_hasChildren_2_STest {

    @Test
    public void testHasChildren() {
        // Create a concrete instance of StatusBase (the class is concrete, but we use an
        // anonymous subclass to avoid any constructor side‑effects).
        StatusBase status = new StatusBase() {};

        // Initially there are no children.
        assertFalse("StatusBase should report no children initially", status.hasChildren());

        // Add a mocked child status.
        Status child = Mockito.mock(Status.class);
        status.add(child);

        // After adding a child, hasChildren() must return true.
        assertTrue("StatusBase should report having children after add()", status.hasChildren());
    }
}
