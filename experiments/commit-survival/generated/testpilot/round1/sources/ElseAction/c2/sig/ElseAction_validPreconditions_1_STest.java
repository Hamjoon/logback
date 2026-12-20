package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.JoranInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ElseAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class ElseAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // 1. Wrong element name – should be rejected immediately.
        // -----------------------------------------------------------------
        ElseAction elseAction = new ElseAction();
        SaxEventInterpretationContext ctxWrongName = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        boolean resultWrongName = elseAction.validPreconditions(ctxWrongName, "notElse", attrs);
        assertFalse("validPreconditions must return false for a non‑else element name", resultWrongName);

        // -----------------------------------------------------------------
        // 2. Correct name but no surrounding <if> model – should be rejected.
        // -----------------------------------------------------------------
        JoranInterpreter interpreter = Mockito.mock(JoranInterpreter.class);
        SaxEventInterpretationContext ctxNoIf = new SaxEventInterpretationContext(interpreter);
        // No model is pushed onto the stack.
        boolean resultNoIf = elseAction.validPreconditions(ctxNoIf, "else", attrs);
        assertFalse("validPreconditions must return false when there is no surrounding IfModel", resultNoIf);

        // -----------------------------------------------------------------
        // 3. Correct name, surrounding <if> whose condition evaluated to FALSE – should be accepted.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctxIfFalse = new SaxEventInterpretationContext(interpreter);
        IfModel ifModelFalse = new IfModel();
        ifModelFalse.setConditionResult(false);   // condition evaluated to FALSE
        ctxIfFalse.pushObject(ifModelFalse);
        boolean resultIfFalse = elseAction.validPreconditions(ctxIfFalse, "else", attrs);
        assertTrue("validPreconditions must return true when <else> follows a false <if> condition", resultIfFalse);

        // -----------------------------------------------------------------
        // 4. Correct name, surrounding <if> whose condition evaluated to TRUE – should be rejected.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctxIfTrue = new SaxEventInterpretationContext(interpreter);
        IfModel ifModelTrue = new IfModel();
        ifModelTrue.setConditionResult(true);    // condition evaluated to TRUE
        ctxIfTrue.pushObject(ifModelTrue);
        boolean resultIfTrue = elseAction.validPreconditions(ctxIfTrue, "else", attrs);
        assertFalse("validPreconditions must return false when <else> follows a true <if> condition", resultIfTrue);
    }
}
