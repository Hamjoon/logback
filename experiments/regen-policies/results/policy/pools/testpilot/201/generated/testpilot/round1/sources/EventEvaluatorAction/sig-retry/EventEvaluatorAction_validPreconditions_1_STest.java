package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        EventEvaluatorAction action = new EventEvaluatorAction();

        // -------------------------------------------------
        // Case 1: correct model type and non‑null name -> should be true
        // -------------------------------------------------
        // SaxEventInterpretationContext has a public constructor that accepts
        // (InterpretationContext, Locator). Passing nulls is sufficient for the test.
        SaxEventInterpretationContext ctxOk = new SaxEventInterpretationContext(null, null);
        ctxOk.pushObject(new EventEvaluatorModel());          // puts the model on the stack
        boolean ok = action.validPreconditions(ctxOk, "myEvaluator", null);
        assertTrue("validPreconditions should return true for correct model and name", ok);

        // -------------------------------------------------
        // Case 2: wrong model type -> should be false
        // -------------------------------------------------
        SaxEventInterpretationContext ctxBadModel = new SaxEventInterpretationContext(null, null);
        ctxBadModel.pushObject(Mockito.mock(Model.class));   // any Model that is NOT EventEvaluatorModel
        boolean badModel = action.validPreconditions(ctxBadModel, "myEvaluator", null);
        assertFalse("validPreconditions should return false when model is not EventEvaluatorModel", badModel);

        // -------------------------------------------------
        // Case 3: null name -> should be false even if model is correct
        // -------------------------------------------------
        SaxEventInterpretationContext ctxNullName = new SaxEventInterpretationContext(null, null);
        ctxNullName.pushObject(new EventEvaluatorModel());
        boolean nullName = action.validPreconditions(ctxNullName, null, null);
        assertFalse("validPreconditions should return false when name is null", nullName);
    }
}
