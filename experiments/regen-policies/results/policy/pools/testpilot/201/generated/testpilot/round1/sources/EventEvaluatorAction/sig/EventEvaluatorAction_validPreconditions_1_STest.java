package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;

public class EventEvaluatorAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        EventEvaluatorAction action = new EventEvaluatorAction();

        // Case 1: correct model type and non‑null name -> should be true
        SaxEventInterpretationContext ctxOk = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxOk.peekObject()).thenReturn(new EventEvaluatorModel());
        boolean ok = action.validPreconditions(ctxOk, "myEvaluator", null);
        assertTrue("validPreconditions should return true for correct model and name", ok);

        // Case 2: wrong model type -> should be false
        SaxEventInterpretationContext ctxBadModel = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxBadModel.peekObject()).thenReturn(Mockito.mock(Model.class));
        boolean badModel = action.validPreconditions(ctxBadModel, "myEvaluator", null);
        assertFalse("validPreconditions should return false when model is not EventEvaluatorModel", badModel);

        // Case 3: null name -> should be false even if model is correct
        SaxEventInterpretationContext ctxNullName = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxNullName.peekObject()).thenReturn(new EventEvaluatorModel());
        boolean nullName = action.validPreconditions(ctxNullName, null, null);
        assertFalse("validPreconditions should return false when name is null", nullName);
    }
}
