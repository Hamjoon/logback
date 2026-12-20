package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateNameAttribute_3_STest {

    @Test
    public void testValidateNameAttribute() {
        // ---------- scenario 1: missing "name" attribute ----------
        // mock the interpretation context (its behaviour is not used for this test)
        SaxEventInterpretationContext icMissing = mock(SaxEventInterpretationContext.class);
        // mock the Attributes object to return null for the "name" attribute
        Attributes attrsMissing = mock(Attributes.class);
        when(attrsMissing.getValue("name")).thenReturn(null);

        // mock the ContextAware that will receive the error message
        ContextAware caMissing = mock(ContextAware.class);

        // PreconditionValidator expects: ContextAware, SaxEventInterpretationContext,
        // the attribute name to check, and the Attributes instance.
        PreconditionValidator validatorMissing =
                new PreconditionValidator(caMissing, icMissing, "name", attrsMissing);
        validatorMissing.validateNameAttribute();

        // verify that an error was reported exactly once
        verify(caMissing, times(1)).addError(anyString());
        // no other interactions should have happened
        verifyNoMoreInteractions(caMissing);

        // ---------- scenario 2: valid "name" attribute ----------
        SaxEventInterpretationContext icPresent = mock(SaxEventInterpretationContext.class);
        Attributes attrsPresent = mock(Attributes.class);
        when(attrsPresent.getValue("name")).thenReturn("myLogger");

        ContextAware caPresent = mock(ContextAware.class);

        PreconditionValidator validatorPresent =
                new PreconditionValidator(caPresent, icPresent, "name", attrsPresent);
        validatorPresent.validateNameAttribute();

        // verify that no error was reported when the attribute is present
        verify(caPresent, never()).addError(anyString());
        // also ensure no other interactions
        verifyNoMoreInteractions(caPresent);
    }
}
