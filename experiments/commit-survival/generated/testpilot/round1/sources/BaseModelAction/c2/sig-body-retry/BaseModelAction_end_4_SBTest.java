package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BaseModelAction_end_4_SBTest {

    /**
     * A minimal concrete implementation of {@link BaseModelAction} so that we can
     * instantiate it and invoke the {@code end} method.
     */
    private static class TestModelAction extends BaseModelAction {
        @Override
        public void begin(SaxEventInterpretationContext context, String name,
                          Attributes attributes) throws ActionException {
            // no‑op for this test
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext context,
                                          String name,
                                          Attributes attributes) throws ActionException {
            // Not needed for the current test scenarios – return null.
            return null;
        }
    }

    @Test
    public void testEnd() throws ActionException {
        /* --------------------------------------------------------------
         * Scenario 1 – normal flow (no error, parent model present)
         * -------------------------------------------------------------- */
        TestModelAction action = new TestModelAction();

        // a concrete Model instance for the current model
        Model child = new Model() {
            @Override
            public String getModelName() {
                return "child";
            }
        };

        // mock the parent model – we want to verify that addSubModel is called
        Model parent = mock(Model.class);

        // wire the action's fields
        action.currentModel = child;
        action.parentModel = parent;
        action.inError = false;

        // mock the interpretation context – peekModel should return the child
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        when(ctx.peekModel()).thenReturn(child);

        // invoke the method under test
        action.end(ctx, "someElement");

        // verify that the child was added to the parent and the model was popped
        verify(parent, times(1)).addSubModel(child);
        verify(ctx, times(1)).popModel();

        /* --------------------------------------------------------------
         * Scenario 2 – early return because the action is in error state
         * -------------------------------------------------------------- */
        TestModelAction errorAction = new TestModelAction();
        errorAction.inError = true;               // simulate error condition
        errorAction.currentModel = child;         // values are irrelevant
        errorAction.parentModel = parent;

        // a fresh mock – we expect **no** interaction at all
        SaxEventInterpretationContext errorCtx = mock(SaxEventInterpretationContext.class);
        when(errorCtx.peekModel()).thenReturn(child); // even if called, it must not be

        // invoke; should return immediately
        errorAction.end(errorCtx, "someElement");

        // verify that the context was never touched (no peek, no pop, etc.)
        verifyNoInteractions(errorCtx);
        // also verify that the parent model was not asked to add a sub‑model
        verify(parent, never()).addSubModel(any(Model.class));
    }
}
