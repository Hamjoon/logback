package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests the {@link BaseModelAction#end(SaxEventInterpretationContext, String)} method.
 */
public class BaseModelAction_end_4_SBTest {

    /**
     * A concrete subclass that records warnings emitted via {@code addWarn}.
     * It also provides a dummy implementation of the abstract {@code buildCurrentModel}
     * method required by {@link BaseModelAction}.
     */
    private static class TestAction extends BaseModelAction {

        /** Captured warning message (if any). */
        String warnedMessage = null;

        /** {@inheritDoc} */
        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext context,
                                      String elementName,
                                      Attributes attributes) {
            // The tests exercise only the {@code end} method, so returning {@code null}
            // is sufficient.  Sub‑classes that need a real model would override this.
            return null;
        }

        /** {@inheritDoc} */
        @Override
        public void addWarn(String msg) {
            // Record the warning so the test can assert on it.
            warnedMessage = msg;
        }
    }

    @Test
    public void testEnd() throws ActionException {
        // --------------------------------------------------------------------
        // Scenario 1 : normal flow – parentModel present, peeked model equals currentModel
        // --------------------------------------------------------------------
        TestAction action = new TestAction();

        // mock models
        Model currentModel = Mockito.mock(Model.class);
        Model parentModel = Mockito.mock(Model.class);

        // mock interpretation context
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctx.peekModel()).thenReturn(currentModel);

        // set protected fields directly (they are protected in BaseModelAction)
        action.currentModel = currentModel;
        action.parentModel = parentModel;
        action.inError = false; // not in error state

        // invoke the method under test
        action.end(ctx, "someElement");

        // verify that the parent received the sub‑model and the context popped the model
        Mockito.verify(parentModel).addSubModel(currentModel);
        Mockito.verify(ctx).popModel();

        // no warning should have been emitted
        assertNull("No warning expected when models match", action.warnedMessage);

        // --------------------------------------------------------------------
        // Scenario 2 : mismatch – peeked model differs from currentModel, no parent
        // --------------------------------------------------------------------
        // reset mocks for a clean second scenario
        Mockito.reset(ctx);
        action = new TestAction(); // fresh action instance
        Model anotherCurrent = Mockito.mock(Model.class);
        Model differentModel = Mockito.mock(Model.class);

        Mockito.when(ctx.peekModel()).thenReturn(differentModel);

        action.currentModel = anotherCurrent;
        action.parentModel = null; // no parent
        action.inError = false;

        // invoke again
        action.end(ctx, "someElement");

        // verify that no interaction with parent (since it is null) and no pop occurs
        Mockito.verifyNoInteractions(parentModel);
        Mockito.verifyNoMoreInteractions(ctx);

        // a warning must have been recorded
        assertNotNull("A warning should be emitted when the top model differs", action.warnedMessage);
        assertThat(action.warnedMessage, containsString("The object"));
        assertThat(action.warnedMessage, containsString("wholly unexpected"));
    }
}
