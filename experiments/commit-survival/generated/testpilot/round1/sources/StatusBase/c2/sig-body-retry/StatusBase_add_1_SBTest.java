package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link StatusBase#add(Status)}.
 */
public class StatusBase_add_1_SBTest {

    @Test
    public void testAdd() throws Exception {
        // Arrange – create a concrete StatusBase instance (BasicStatus) and a mock child Status
        StatusBase parent = new BasicStatus(Status.INFO, "parent", null);
        Status child = Mockito.mock(Status.class);

        // Act – add the child
        parent.add(child);

        // Assert – the internal children list must be created, contain exactly one element,
        // and that element must be the same instance we added.
        Field childrenField = StatusBase.class.getDeclaredField("childrenList");
        childrenField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> children = (List<Status>) childrenField.get(parent);

        assertNotNull("childrenList should be instantiated after first add()", children);
        assertEquals("childrenList should contain exactly one element", 1, children.size());
        assertSame("The stored child should be the same instance that was added", child, children.get(0));

        // Act & Assert – adding a null child must throw NullPointerException with the expected message
        try {
            parent.add(null);
            fail("Expected NullPointerException when adding a null Status");
        } catch (NullPointerException npe) {
            assertEquals("Null values are not valid Status.", npe.getMessage());
        }
    }
}
