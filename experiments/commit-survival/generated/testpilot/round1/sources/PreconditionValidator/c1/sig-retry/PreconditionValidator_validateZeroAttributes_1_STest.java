package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateZeroAttributes_1_STest {

    @Test
    public void testValidateZeroAttributes() {
        // ---------- case 1: element has zero attributes (no error expected) ----------
        SaxEventInterpretationContext icZero = mock(SaxEventInterpretationContext.class);
        ContextAware caZero = mock(ContextAware.class);
        Attributes attrsZero = mock(Attributes.class);
        when(attrsZero.getLength()).thenReturn(0);

        // elementPath is required by the constructor, give a dummy value
        String elementPath = "dummyElement";

        PreconditionValidator validatorZero = new PreconditionValidator(caZero, icZero, elementPath, attrsZero);
        validatorZero.validateZeroAttributes();

        // verify that no error was reported
        verify(caZero, never()).addError(anyString());

        // ---------- case 2: element has at least one attribute (error expected) ----------
        SaxEventInterpretationContext icNonZero = mock(SaxEventInterpretationContext.class);
        ContextAware caNonZero = mock(ContextAware.class);
        Attributes attrsNonZero = mock(Attributes.class);
        when(attrsNonZero.getLength()).thenReturn(1);
        // depending on implementation PreconditionValidator may call getLocalName or getQName
        when(attrsNonZero.getLocalName(0)).thenReturn("unexpectedAttr");
        when(attrsNonZero.getQName(0)).thenReturn("unexpectedAttr");
        when(attrsNonZero.getValue(0)).thenReturn("someValue");

        PreconditionValidator validatorNonZero = new PreconditionValidator(caNonZero, icNonZero, elementPath, attrsNonZero);
        validatorNonZero.validateZeroAttributes();

        // verify that an error was reported and that it mentions the offending attribute name
        verify(caNonZero, times(1)).addError(argThat(msg ->
                msg != null && msg.contains("unexpectedAttr")
        ));
    }
}
