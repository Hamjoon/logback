package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateNameAttribute_3_STest {

    @Test
    public void testValidateNameAttribute() {
        // ---------- scenario 1: missing "name" attribute ----------
        SaxEventInterpretationContext icMissing = mock(SaxEventInterpretationContext.class);
        // the context returns null (or empty) for the "name" attribute
        when(icMissing.getAttribute("name")).thenReturn(null);

        ContextAware caMissing = mock(ContextAware.class);

        // PreconditionValidator is constructed with the interpretation context and the
        // context‑aware object that will receive the error message.
        PreconditionValidator validatorMissing = new PreconditionValidator(icMissing, caMissing);
        validatorMissing.validateNameAttribute();

        // verify that an error was reported
        verify(caMissing, times(1)).addError(anyString());
        // no other interactions should have happened
        verifyNoMoreInteractions(caMissing);

        // ---------- scenario 2: valid "name" attribute ----------
        SaxEventInterpretationContext icPresent = mock(SaxEventInterpretationContext.class);
        when(icPresent.getAttribute("name")).thenReturn("myLogger");

        ContextAware caPresent = mock(ContextAware.class);

        PreconditionValidator validatorPresent = new PreconditionValidator(icPresent, caPresent);
        validatorPresent.validateNameAttribute();

        // verify that no error was reported when the attribute is present
        verify(caPresent, never()).addError(anyString());
        // also ensure no other interactions
        verifyNoMoreInteractions(caPresent);
    }
}
