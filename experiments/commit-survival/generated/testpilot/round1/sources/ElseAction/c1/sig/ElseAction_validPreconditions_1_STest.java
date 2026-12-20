package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ElseAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Arrange – common objects
        // --------------------------------------------------------------------
        Attributes attributes = Mockito.mock(Attributes.class);
        ElseAction elseAction = new ElseAction();

        // --------------------------------------------------------------------
        // 1️⃣  Valid pre‑conditions: name == "else" and the top of the stack is an IfModel
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxValid = Mockito.mock(SaxEventInterpretationContext.class);
        IfModel ifModel = Mockito.mock(IfModel.class);
        // (If ElseAction checks the condition result we do not need to stub it – the mock will simply return the default false.)
        Mockito.when(ctxValid.peekObject()).thenReturn(ifModel);

        boolean ok = elseAction.validPreconditions(ctxValid, "else", attributes);
        assertTrue("When the element name is \"else\" and an IfModel is on the stack, validPreconditions should return true.", ok);

        // --------------------------------------------------------------------
        // 2️⃣  Invalid element name – should be rejected
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxBadName = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxBadName.peekObject()).thenReturn(ifModel);

        boolean badName = elseAction.validPreconditions(ctxBadName, "notElse", attributes);
        assertFalse("A name other than \"else\" must cause validPreconditions to return false.", badName);

        // --------------------------------------------------------------------
        // 3️⃣  No preceding IfModel – should be rejected
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxNoIf = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxNoIf.peekObject()).thenReturn(new Object()); // not an IfModel

        boolean noIf = elseAction.validPreconditions(ctxNoIf, "else", attributes);
        assertFalse("When the object on the stack is not an IfModel, validPreconditions must return false.", noIf);
    }
}
