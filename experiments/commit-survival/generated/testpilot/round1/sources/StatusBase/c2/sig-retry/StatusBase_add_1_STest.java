package ch.qos.logback.core.status;

import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusBase#add(Status)}.
 */
public class StatusBase_add_1_STest {

    @Test
    public void testAdd() {
        // Arrange: create a parent status and a child status.
        InfoStatus parent = new InfoStatus("parent", null);
        InfoStatus child = new InfoStatus("child", null);

        // Pre‑conditions
        assertTrue("Parent should start with no children", parent.getStatusList().isEmpty());
        assertNull("Child should have no origin before being added", child.getOrigin());

        // Act: add the child to the parent.
        parent.add(child);

        // Assert: the child is stored in the parent's children list.
        assertEquals("Parent should contain exactly one child after add", 1, parent.getStatusList().size());
        assertSame("The stored child must be the same instance that was added",
                child, parent.getStatusList().get(0));

        // Assert: the child's origin (its parent) is set correctly.
        assertSame("Child's origin must be the parent after add", parent, child.getOrigin());

        // Act & Assert: adding a null child must be a no‑op and must not throw.
        parent.add(null);
        assertEquals("Adding null must not change the number of children",
                1, parent.getStatusList().size());
    }
}
