package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class EventEvaluatorAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() throws Exception {
        // -----------------------------------------------------------------
        // Prepare the Action instance and make the protected method accessible
        // -----------------------------------------------------------------
        EventEvaluatorAction action = new EventEvaluatorAction();
        Method validPreconditions = EventEvaluatorAction.class
                .getDeclaredMethod("validPreconditions",
                        SaxEventInterpretationContext.class,
                        String.class,
                        Attributes.class);
        validPreconditions.setAccessible(true);

        // -----------------------------------------------------------------
        // 1) Happy path – parent is EventEvaluatorModel and "class" attribute present
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctxHappy = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxHappy.peekObject()).thenReturn(new EventEvaluatorModel());

        Attributes attrsHappy = Mockito.mock(Attributes.class);
        Mockito.when(attrsHappy.getValue("class")).thenReturn("com.example.MyEvaluator");

        boolean happyResult = (Boolean) validPreconditions.invoke(action, ctxHappy, "evaluator", attrsHappy);
        assertTrue("validPreconditions should return true when parent is EventEvaluatorModel and class attribute is set", happyResult);

        // -----------------------------------------------------------------
        // 2) Wrong parent type – parent is a generic Model (not EventEvaluatorModel)
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctxWrongParent = Mockito.mock(SaxEventInterpretationContext.class);
        Model genericModel = Mockito.mock(Model.class);
        Mockito.when(ctxWrongParent.peekObject()).thenReturn(genericModel);

        Attributes attrsWithClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithClass.getValue("class")).thenReturn("com.example.MyEvaluator");

        boolean wrongParentResult = (Boolean) validPreconditions.invoke(action, ctxWrongParent, "evaluator", attrsWithClass);
        assertFalse("validPreconditions should return false when parent is not an EventEvaluatorModel", wrongParentResult);

        // -----------------------------------------------------------------
        // 3) Missing "class" attribute – parent is correct but attribute is null
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctxMissingAttr = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxMissingAttr.peekObject()).thenReturn(new EventEvaluatorModel());

        Attributes attrsMissing = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissing.getValue("class")).thenReturn(null); // attribute absent

        boolean missingAttrResult = (Boolean) validPreconditions.invoke(action, ctxMissingAttr, "evaluator", attrsMissing);
        assertFalse("validPreconditions should return false when the required 'class' attribute is missing", missingAttrResult);
    }
}
