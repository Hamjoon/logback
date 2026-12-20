package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_add_1_SBTest {

    @Test
    public void testAdd() {
        // create a parent StatusBase instance (concrete via anonymous subclass)
        StatusBase parent = new StatusBase() {};

        // before any add the internal children list is null
        assertNull(getChildrenList(parent));

        // add a non‑null child
        StatusBase child = new StatusBase() {};
        parent.add(child);

        // after adding the list must be instantiated and contain the child
        assertNotNull(getChildrenList(parent));
        assertEquals(1, getChildrenList(parent).size());
        assertSame(child, getChildrenList(parent).get(0));

        // adding a null child must throw NPE with the exact message
        try {
            parent.add(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            assertEquals("Null values are not valid Status.", e.getMessage());
        }
    }

    // -----------------------------------------------------------------
    // Helper that uses reflection to read the private `childrenList` field.
    // This avoids relying on any package‑private accessor that might change.
    // -----------------------------------------------------------------
    @SuppressWarnings("unchecked")
    private java.util.List<Status> getChildrenList(StatusBase sb) {
        try {
            java.lang.reflect.Field f = StatusBase.class.getDeclaredField("childrenList");
            f.setAccessible(true);
            return (java.util.List<Status>) f.get(sb);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
