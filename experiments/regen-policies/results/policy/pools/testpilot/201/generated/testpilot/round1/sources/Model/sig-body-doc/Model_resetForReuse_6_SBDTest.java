package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Model#resetForReuse()}.
 */
public class Model_resetForReuse_6_SBDTest {

    /**
     * Simple concrete subclass of {@link Model} that exposes the internal state
     * for verification.
     */
    private static class TestModel extends Model {
        boolean isHandled() {
            return handled;
        }

        boolean isSkipped() {
            return skipped;
        }

        void addSub(Model sub) {
            subModels.add(sub);
        }
    }

    @Test
    public void testResetForReuse() {
        // Create a child model and set its state to true.
        TestModel child = new TestModel();
        child.handled = true;
        child.skipped = true;

        // Create a parent model, also set its state to true, and attach the child.
        TestModel parent = new TestModel();
        parent.handled = true;
        parent.skipped = true;
        parent.addSub(child);

        // Verify pre‑conditions.
        assertTrue(parent.isHandled());
        assertTrue(parent.isSkipped());
        assertTrue(child.isHandled());
        assertTrue(child.isSkipped());

        // Invoke the method under test.
        parent.resetForReuse();

        // Verify that the parent’s flags have been cleared.
        assertFalse(parent.isHandled());
        assertFalse(parent.isSkipped());

        // Verify that the child’s flags have also been cleared (recursive call).
        assertFalse(child.isHandled());
        assertFalse(child.isSkipped());
    }
}
