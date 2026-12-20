package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getEffectiveLevel_6_STest {

    /**
     * Minimal concrete implementation of the abstract {@link StatusBase}.
     * The constructor forwards the level, a dummy message and a {@code null}
     * origin to the superclass constructor, which is the only way to set the
     * level in {@code StatusBase}.
     */
    private static class MyStatus extends StatusBase {
        MyStatus(int level) {
            super(level, "test-message", null);
        }
    }

    @Test
    public void testGetEffectiveLevel() {
        // 1. Stand‑alone status – no parent, no explicit effective level.
        MyStatus solo = new MyStatus(Status.WARN);
        assertEquals("Effective level should fall back to its own level when no parent is set",
                Status.WARN, solo.getEffectiveLevel());

        // 2. Child inherits level from parent when neither has an explicit effective level.
        MyStatus parent = new MyStatus(Status.INFO);
        MyStatus child = new MyStatus(Status.ERROR); // child's own level is irrelevant here
        child.setParent(parent);
        assertEquals("Child should inherit the parent's level as effective level",
                Status.INFO, child.getEffectiveLevel());

        // 3. Parent has an explicit effective level – child should inherit that.
        parent.setEffectiveLevel(Status.DEBUG);
        assertEquals("Child should inherit the parent's explicit effective level",
                Status.DEBUG, child.getEffectiveLevel());

        // 4. Child defines its own effective level – it overrides any inherited value.
        child.setEffectiveLevel(Status.ERROR);
        assertEquals("Child's own effective level should take precedence over inherited value",
                Status.ERROR, child.getEffectiveLevel());
    }
}
