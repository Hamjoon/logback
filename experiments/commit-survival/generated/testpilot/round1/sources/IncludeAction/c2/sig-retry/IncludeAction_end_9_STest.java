package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import org.junit.Assert;
import org.junit.Test;

/**
 * Unit test for {@link IncludeAction#end(SaxEventInterpretationContext, String)}.
 *
 * The test verifies that the {@code end} method correctly removes the {@link IncludeModel}
 * from the {@link SaxEventInterpretationContext} when the required {@code resource}
 * attribute is missing (empty).  This path does not require any static‑method mocking
 * or file‑system access.
 */
public class IncludeAction_end_9_STest {

    /**
     * A small concrete subclass that exposes the protected {@code objectStack}
     * from {@link SaxEventInterpretationContext} so that the test can inspect its size.
     */
    private static final class TestInterpretationContext extends SaxEventInterpretationContext {
        TestInterpretationContext() {
            super(new ContextBase());
        }

        int stackSize() {
            // {@code objectStack} is a protected field in the superclass
            return this.objectStack.size();
        }
    }

    @Test
    public void testEndRemovesIncludeModelWhenResourceIsEmpty() throws ActionException {
        // --------------------------------------------------- Arrange
        IncludeAction action = new IncludeAction();

        // Use a real interpretation context (no mocking required)
        TestInterpretationContext context = new TestInterpretationContext();

        // Create an IncludeModel with an empty resource – this triggers the early‑return path
        IncludeModel includeModel = new IncludeModel();
        includeModel.setResource(""); // empty → treated as missing

        // Push the model onto the context stack as the action expects it to be on top
        context.pushObject(includeModel);
        Assert.assertEquals("Pre‑condition: stack should contain the model", 1, context.stackSize());

        // --------------------------------------------------- Act
        action.end(context, "include");

        // --------------------------------------------------- Assert
        // After execution the model must have been popped from the stack
        Assert.assertEquals("The IncludeModel should have been removed from the stack", 0, context.stackSize());
    }
}
