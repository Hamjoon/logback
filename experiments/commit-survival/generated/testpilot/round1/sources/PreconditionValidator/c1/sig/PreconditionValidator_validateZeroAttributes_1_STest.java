package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PreconditionValidator_validateZeroAttributes_1_STest {

    @Test
    public void testValidateZeroAttributes() {
        // ---------- case 1: element has zero attributes (no error expected) ----------
        SaxEventInterpretationContext icZero = Mockito.mock(SaxEventInterpretationContext.class);
        ContextAware caZero = Mockito.mock(ContextAware.class);
        Mockito.when(icZero.getAttributeCount()).thenReturn(0);

        PreconditionValidator validatorZero = new PreconditionValidator(icZero, caZero);
        validatorZero.validateZeroAttributes();

        // verify that no error was reported
        Mockito.verify(caZero, Mockito.never()).addError(Mockito.anyString());

        // ---------- case 2: element has at least one attribute (error expected) ----------
        SaxEventInterpretationContext icNonZero = Mockito.mock(SaxEventInterpretationContext.class);
        ContextAware caNonZero = Mockito.mock(ContextAware.class);
        Mockito.when(icNonZero.getAttributeCount()).thenReturn(1);
        Mockito.when(icNonZero.getAttributeName(0)).thenReturn("unexpectedAttr");
        Mockito.when(icNonZero.getAttributeValue(0)).thenReturn("someValue");
        // element path may be used in the error message; provide a dummy value
        Mockito.when(icNonZero.getElementPath()).thenReturn("dummyElement");

        PreconditionValidator validatorNonZero = new PreconditionValidator(icNonZero, caNonZero);
        validatorNonZero.validateZeroAttributes();

        // verify that an error was reported and that it mentions the offending attribute name
        Mockito.verify(caNonZero, Mockito.times(1)).addError(Mockito.argThat(msg ->
                msg != null && msg.contains("unexpectedAttr")
        ));
    }
}
