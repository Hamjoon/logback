package ch.qos.logback.core.status;

import org.junit.Test;

import static org.junit.Assert.*;

public class StatusBase_getEffectiveLevel_6_STest {

    /**
     * Simple concrete implementation of {@link StatusBase} used only for testing.
     */
    private static class SimpleStatus extends StatusBase {
        SimpleStatus(int level, String message) {
            super(level, message);
        }
    }

    @Test
    public void testGetEffectiveLevel() {
        // parent with a lower level (INFO)
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent");
        // child with a higher level (ERROR)
        SimpleStatus child = new SimpleStatus(Status.ERROR, "child");

        // attach parent
        child.setParent(parent);

        // effective level should be the higher of the two (ERROR)
        assertEquals(Status.ERROR, child.getEffectiveLevel());

        // now make parent more severe than child
        parent.setLevel(Status.ERROR);
        child.setLevel(Status.WARN);

        // effective level should now reflect the parent's level (ERROR)
        assertEquals(Status.ERROR, child.getEffectiveLevel());

        // finally, when child is more severe than parent again
        parent.setLevel(Status.INFO);
        child.setLevel(Status.ERROR);

        // effective level should be child's own level (ERROR)
        assertEquals(Status.ERROR, child.getEffectiveLevel());
    }
}
