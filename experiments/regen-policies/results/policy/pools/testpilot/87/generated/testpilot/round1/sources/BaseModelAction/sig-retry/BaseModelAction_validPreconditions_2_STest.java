package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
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
        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            // Not needed for these tests
            return null;
        }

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
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpretationContext ctxNoModel = new SaxEventInterpretationContext(mockContext);
        // stack is empty
        boolean resultNoModel = action.callValidPreconditions(ctxNoModel, "someElement", null);
        assertFalse("validPreconditions should return false when no model is present", resultNoModel);

        // --------------------------------------------------------------------
        // 2. Model present with no parent → should return true
        // --------------------------------------------------------------------
        Model rootModel = Mockito.mock(Model.class);
        Mockito.when(rootModel.getParent()).thenReturn(null);
        SaxEventInterpretationContext ctxRoot = new SaxEventInterpretationContext(mockContext);
        ctxRoot.pushObject(rootModel);
        boolean resultRoot = action.callValidPreconditions(ctxRoot, "someElement", null);
        assertTrue("validPreconditions should return true when a model without a parent is present", resultRoot);

        // --------------------------------------------------------------------
        // 3. Model present but already attached to a parent → should return false
        // --------------------------------------------------------------------
        Model parentModel = Mockito.mock(Model.class);
        Model childModel = Mockito.mock(Model.class);
        Mockito.when(childModel.getParent()).thenReturn(parentModel); // simulate a model that already has a parent
        SaxEventInterpretationContext ctxChild = new SaxEventInterpretationContext(mockContext);
        ctxChild.pushObject(childModel);
        boolean resultChild = action.callValidPreconditions(ctxChild, "someElement", null);
        assertFalse("validPreconditions should return false when the model already has a parent", resultChild);
    }
}
