package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateNameAttribute_3_STest {

    @Test
    public void testValidateNameAttribute() {
        // ----- scenario 1: attribute is present, no error should be reported -----
        SaxEventInterpretationContext icPresent = mock(SaxEventInterpretationContext.class);
        when(icPresent.getAttribute("name")).thenReturn("myLogger");

        PreconditionValidator validatorPresent = spy(new PreconditionValidator());
        validatorPresent.validateNameAttribute(icPresent, "name");

        // verify that addError was never invoked
        verify(validatorPresent, never()).addError(anyString());

        // ----- scenario 2: attribute is missing (null), an error should be reported -----
        SaxEventInterpretationContext icMissing = mock(SaxEventInterpretationContext.class);
        when(icMissing.getAttribute("name")).thenReturn(null);

        PreconditionValidator validatorMissing = spy(new PreconditionValidator());
        validatorMissing.validateNameAttribute(icMissing, "name");

        // verify that addError was called exactly once with the expected message
        verify(validatorMissing, times(1)).addError("Missing \"name\" attribute");
    }
}
