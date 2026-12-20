package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Stack;

import static org.junit.Assert.*;

public class PreconditionValidator_validateNameAttribute_3_SBTest {

    @Test
    public void testValidateNameAttribute() {
        // -------------------------------------------------
        // Scenario 1: the "name" attribute is present and non‑empty
        // -------------------------------------------------
        SaxEventInterpretationContext icPresent = Mockito.mock(SaxEventInterpretationContext.class);
        Stack<Object> stackPresent = new Stack<>();
        ElementPath epPresent = Mockito.mock(ElementPath.class);
        Mockito.when(epPresent.getAttribute(JoranConstants.NAME_ATTRIBUTE)).thenReturn("myName");
        stackPresent.push(epPresent);
        Mockito.when(icPresent.getElementPath()).thenReturn(stackPresent);

        PreconditionValidator validatorPresent = new PreconditionValidator();
        validatorPresent.setInterpretationContext(icPresent);

        PreconditionValidator resultPresent = validatorPresent.validateNameAttribute();

        assertNotNull("Validator should return itself when the name attribute is present", resultPresent);
        assertSame("Returned instance should be the same validator", validatorPresent, resultPresent);

        // -------------------------------------------------
        // Scenario 2: the "name" attribute is missing (null)
        // -------------------------------------------------
        SaxEventInterpretationContext icMissing = Mockito.mock(SaxEventInterpretationContext.class);
        Stack<Object> stackMissing = new Stack<>();
        ElementPath epMissing = Mockito.mock(ElementPath.class);
        Mockito.when(epMissing.getAttribute(JoranConstants.NAME_ATTRIBUTE)).thenReturn(null);
        stackMissing.push(epMissing);
        Mockito.when(icMissing.getElementPath()).thenReturn(stackMissing);

        PreconditionValidator validatorMissing = new PreconditionValidator();
        validatorMissing.setInterpretationContext(icMissing);

        PreconditionValidator resultMissing = validatorMissing.validateNameAttribute();

        assertNull("Validator should return null when the name attribute is missing", resultMissing);
    }
}
