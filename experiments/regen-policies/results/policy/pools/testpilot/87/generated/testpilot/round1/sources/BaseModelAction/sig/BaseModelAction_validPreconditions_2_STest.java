package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BaseModelAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class BaseModelAction_validPreconditions_2_STest {

    /**
     * A concrete subclass that simply exposes the protected {@code validPreconditions}
     * method so that it can be invoked from the test.
     */
    private static class TestAction extends BaseModelAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        TestAction action = new TestAction();

        // --------------------------------------------------------------------
        // 1. No model on the context stack → should return false
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxNoModel = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxNoModel.peekObject()).thenReturn(null);
        boolean resultNoModel = action.callValidPreconditions(ctxNoModel, "someElement", null);
        assertFalse("validPreconditions should return false when no model is present", resultNoModel);

        // --------------------------------------------------------------------
        // 2. Model present with no parent → should return true
        // --------------------------------------------------------------------
        Model rootModel = new Model() { };
        SaxEventInterpretationContext ctxRoot = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxRoot.peekObject()).thenReturn(rootModel);
        boolean resultRoot = action.callValidPreconditions(ctxRoot, "someElement", null);
        assertTrue("validPreconditions should return true when a model without a parent is present", resultRoot);

        // --------------------------------------------------------------------
        // 3. Model present but already attached to a parent → should return false
        // --------------------------------------------------------------------
        Model parentModel = new Model() { };
        Model childModel = new Model() { };
        childModel.setParent(parentModel); // simulate a model that already has a parent
        SaxEventInterpretationContext ctxChild = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxChild.peekObject()).thenReturn(childModel);
        boolean resultChild = action.callValidPreconditions(ctxChild, "someElement", null);
        assertFalse("validPreconditions should return false when the model already has a parent", resultChild);
    }
}
