package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.matches;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateValueAttribute_4_SBTest {

    @Test
    public void testValidateValueAttribute() {
        // --------- missing "value" attribute ----------
        SaxEventInterpretationContext icMissing = mock(SaxEventInterpretationContext.class);
        when(icMissing.getAttribute(JoranConstants.VALUE_ATTR)).thenReturn(null);
        PreconditionValidator validatorMissing = spy(new PreconditionValidator(icMissing));

        validatorMissing.validateValueAttribute();

        verify(validatorMissing, times(1))
                .addError(matches("Missing required attribute \"value\""));

        // --------- empty "value" attribute ----------
        SaxEventInterpretationContext icEmpty = mock(SaxEventInterpretationContext.class);
        when(icEmpty.getAttribute(JoranConstants.VALUE_ATTR)).thenReturn("");
        PreconditionValidator validatorEmpty = spy(new PreconditionValidator(icEmpty));

        validatorEmpty.validateValueAttribute();

        verify(validatorEmpty, times(1))
                .addError(matches("Empty value for required attribute \"value\""));

        // --------- valid "value" attribute ----------
        SaxEventInterpretationContext icValid = mock(SaxEventInterpretationContext.class);
        when(icValid.getAttribute(JoranConstants.VALUE_ATTR)).thenReturn("someValue");
        PreconditionValidator validatorValid = spy(new PreconditionValidator(icValid));

        validatorValid.validateValueAttribute();

        // No error should be added for a proper value
        verify(validatorValid, never()).addError(anyString());
    }
}
