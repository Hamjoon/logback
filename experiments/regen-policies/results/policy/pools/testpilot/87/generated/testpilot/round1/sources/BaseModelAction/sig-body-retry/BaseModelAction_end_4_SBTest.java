package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BaseModelAction_end_4_SBTest {

    /**
     * Tests the {@code end} method of {@link BaseModelAction}.
     *
     * <p>The test covers three distinct situations in a single method (as required):
     *
     * <ul>
     *   <li>Normal execution where {@code parentModel} is non‑null and the model on the
     *       interpretation context stack matches {@code currentModel}. The method should
     *       add the current model to the parent and pop the model from the context.</li>
     *   <li>Execution where {@code parentModel} is {@code null}. No interaction with the
     *       context or the parent model should occur.</li>
     *   <li>Execution when {@code inError} is {@code true}. The method must return
     *       immediately without touching the context.</li>
     * </ul>
     *
     * <p>All interactions are verified with Mockito.</p>
     */
    @Test
    public void testEnd() throws ActionException {
        // --------------------------------------------------------------------
        // 1. Normal case – parentModel != null, currentModel == peeked model
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        Model currentModel = mock(Model.class);
        Model parentModel = mock(Model.class);

        // The context should return the current model when peeked.
        when(ctx.peekModel()).thenReturn(currentModel);

        // Concrete action exposing the protected fields.
        BaseModelAction action = new BaseModelAction() {
            {
                this.currentModel = currentModel;
                this.parentModel = parentModel;
                this.inError = false;
            }

            @Override
            public void begin(SaxEventInterpretationContext context,
                              String name,
                              Map<String, String> attributes) throws ActionException {
                // No‑op for this test.
            }

            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext context,
                                              String name,
                                              Attributes attributes) {
                // Not used in this test.
                return null;
            }
        };

        // Invoke the method under test.
        action.end(ctx, "element");

        // Verify that the parent received the sub‑model and the context popped the model.
        verify(parentModel, times(1)).addSubModel(currentModel);
        verify(ctx, times(1)).popModel();

        // No other interactions should have happened.
        verifyNoMoreInteractions(parentModel, ctx, currentModel);

        // --------------------------------------------------------------------
        // 2. No parent – parentModel == null
        // --------------------------------------------------------------------
        // Reset mocks for a clean slate.
        reset(ctx, currentModel);
        when(ctx.peekModel()).thenReturn(currentModel);

        BaseModelAction actionNoParent = new BaseModelAction() {
            {
                this.currentModel = currentModel;
                this.parentModel = null; // no parent
                this.inError = false;
            }

            @Override
            public void begin(SaxEventInterpretationContext context,
                              String name,
                              Map<String, String> attributes) throws ActionException {
                // No‑op.
            }

            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext context,
                                              String name,
                                              Attributes attributes) {
                return null;
            }
        };

        actionNoParent.end(ctx, "element");

        // With no parent, addSubModel must not be called and popModel must not be called.
        verify(ctx, never()).popModel();
        // No other interactions with ctx or currentModel.
        verifyNoMoreInteractions(ctx, currentModel);

        // --------------------------------------------------------------------
        // 3. In error state – inError == true
        // --------------------------------------------------------------------
        reset(ctx, currentModel, parentModel);
        // Even if the context would return a model, the method should exit early.
        when(ctx.peekModel()).thenReturn(currentModel);

        BaseModelAction actionInError = new BaseModelAction() {
            {
                this.currentModel = currentModel;
                this.parentModel = parentModel;
                this.inError = true; // error flag set
            }

            @Override
            public void begin(SaxEventInterpretationContext context,
                              String name,
                              Map<String, String> attributes) throws ActionException {
                // No‑op.
            }

            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext context,
                                              String name,
                                              Attributes attributes) {
                return null;
            }
        };

        actionInError.end(ctx, "element");

        // No interaction with the context or the parent model must occur.
        verifyNoInteractions(ctx, parentModel, currentModel);
    }
}
