package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextAware;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.matches;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateValueAttribute_4_SBTest {

    @Test
    public void testValidateValueAttribute() {
        // --------- missing "value" attribute ----------
        ContextAware caMissing = mock(ContextAware.class);
        SaxEventInterpretationContext icMissing = mock(SaxEventInterpretationContext.class);
        Attributes attrsMissing = mock(Attributes.class);
        // simulate attribute not present
        when(icMissing.getAttributeValue(JoranConstants.VALUE_ATTR)).thenReturn(null);
        PreconditionValidator validatorMissing = spy(
                new PreconditionValidator(caMissing, icMissing, "testElement", attrsMissing));

        validatorMissing.validateValueAttribute();

        verify(validatorMissing, times(1))
                .addError(matches("Missing required attribute \"value\""));

        // --------- empty "value" attribute ----------
        ContextAware caEmpty = mock(ContextAware.class);
        SaxEventInterpretationContext icEmpty = mock(SaxEventInterpretationContext.class);
        Attributes attrsEmpty = mock(Attributes.class);
        when(icEmpty.getAttributeValue(JoranConstants.VALUE_ATTR)).thenReturn("");
        PreconditionValidator validatorEmpty = spy(
                new PreconditionValidator(caEmpty, icEmpty, "testElement", attrsEmpty));

        validatorEmpty.validateValueAttribute();

        verify(validatorEmpty, times(1))
                .addError(matches("Empty value for required attribute \"value\""));

        // --------- valid "value" attribute ----------
        ContextAware caValid = mock(ContextAware.class);
        SaxEventInterpretationContext icValid = mock(SaxEventInterpretationContext.class);
        Attributes attrsValid = mock(Attributes.class);
        when(icValid.getAttributeValue(JoranConstants.VALUE_ATTR)).thenReturn("someValue");
        PreconditionValidator validatorValid = spy(
                new PreconditionValidator(caValid, icValid, "testElement", attrsValid));

        validatorValid.validateValueAttribute();

        // No error should be added for a proper value
        verify(validatorValid, never()).addError(anyString());
    }
}
