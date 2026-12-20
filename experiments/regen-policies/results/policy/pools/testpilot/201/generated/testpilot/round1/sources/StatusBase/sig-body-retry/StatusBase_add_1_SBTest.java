package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Test for {@link StatusBase#add(Status)}.
 *
 * The original test tried to instantiate {@code StatusBase} directly, but
 * {@code StatusBase} does not have a no‑arg constructor.  This fixed version
 * introduces a minimal concrete subclass that supplies the required constructor
 * arguments, allowing the test to focus on the behaviour of {@code add(...)}.
 */
public class StatusBase_add_1_SBTest {

    /** Simple concrete implementation of {@link StatusBase} used only for testing. */
    private static class TestStatus extends StatusBase {
        TestStatus() {
            // Use the three‑argument constructor (int level, String message, Object origin)
            super(Status.INFO, "test", TestStatus.class);
        }
    }

    @Test
    public void testAdd() throws Exception {
        // create a parent StatusBase instance
        StatusBase parent = new TestStatus();

        // create a child StatusBase instance and add it
        StatusBase child = new TestStatus();
        parent.add(child);

        // verify that the child was stored in the private childrenList field
        Field childrenField = StatusBase.class.getDeclaredField("childrenList");
        childrenField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> children = (List<Status>) childrenField.get(parent);
        assertNotNull("childrenList should have been initialised", children);
        assertEquals("childrenList should contain exactly one element", 1, children.size());
        assertSame("The stored child should be the one that was added", child, children.get(0));

        // verify that adding a null child throws the expected NPE
        try {
            parent.add(null);
            fail("Expected NullPointerException when adding null");
        } catch (NullPointerException npe) {
            assertEquals("Null values are not valid Status.", npe.getMessage());
        }
    }
}
