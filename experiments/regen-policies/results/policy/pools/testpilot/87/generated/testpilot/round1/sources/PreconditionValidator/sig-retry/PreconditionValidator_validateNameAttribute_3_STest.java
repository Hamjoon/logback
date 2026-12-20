package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateNameAttribute_3_STest {

    @Test
    public void testValidateNameAttribute() {
        // ----- scenario 1: attribute is present, no error should be reported -----
        ContextAware caPresent = mock(ContextAware.class);
        SaxEventInterpretationContext icPresent = mock(SaxEventInterpretationContext.class);
        Attributes attrsPresent = mock(Attributes.class);
        when(attrsPresent.getValue("name")).thenReturn("myLogger");

        PreconditionValidator validatorPresent = spy(
                new PreconditionValidator(caPresent, icPresent, "element", attrsPresent));
        validatorPresent.validateNameAttribute();

        // verify that addError was never invoked
        verify(validatorPresent, never()).addError(anyString());

        // ----- scenario 2: attribute is missing (null), an error should be reported -----
        ContextAware caMissing = mock(ContextAware.class);
        SaxEventInterpretationContext icMissing = mock(SaxEventInterpretationContext.class);
        Attributes attrsMissing = mock(Attributes.class);
        when(attrsMissing.getValue("name")).thenReturn(null);

        PreconditionValidator validatorMissing = spy(
                new PreconditionValidator(caMissing, icMissing, "element", attrsMissing));
        validatorMissing.validateNameAttribute();

        // verify that addError was called exactly once with the expected message
        verify(validatorMissing, times(1)).addError("Missing \"name\" attribute");
    }
}
