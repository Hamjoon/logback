package ch.qos.logback.core.model;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Model#resetForReuse()}.
 */
public class Model_resetForReuse_6_SDTest {

    /**
     * A minimal concrete implementation of {@link Model} required for testing.
     */
    private static class TestModel extends Model {
        @Override
        public String getModelName() {
            return "test-model";
        }
    }

    @Test
    public void testResetForReuse() {
        // Arrange – create a parent‑child hierarchy and assign a context
        TestModel parent = new TestModel();
        TestModel child = new TestModel();

        // establish parent‑child relationship
        child.setParent(parent);
        parent.addChild(child);

        // mock Context
        Context mockContext = Mockito.mock(Context.class);
        child.setContext(mockContext);

        // sanity checks before reset
        assertEquals("Parent should be set", parent, child.getParent());
        assertTrue("Parent should contain child", parent.getChildren().contains(child));
        assertNotNull("Context should be set", child.getContext());

        // Act – reset the child model for reuse
        child.resetForReuse();

        // Assert – all mutable state must be cleared
        assertNull("Parent reference must be cleared", child.getParent());
        assertTrue("Children list must be empty after reset", child.getChildren().isEmpty());
        assertNull("Context must be cleared", child.getContext());
    }
}
