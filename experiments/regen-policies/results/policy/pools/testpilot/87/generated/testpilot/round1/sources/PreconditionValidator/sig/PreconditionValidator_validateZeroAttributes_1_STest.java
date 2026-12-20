package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.anyString;

public class PreconditionValidator_validateZeroAttributes_1_STest {

    @Test
    public void testValidateZeroAttributes() {
        // ----------- Scenario 1: element has zero attributes -----------
        SaxEventInterpretationContext icZero = Mockito.mock(SaxEventInterpretationContext.class);
        ContextAware caZero = Mockito.mock(ContextAware.class);
        Mockito.when(icZero.getAttributeMap()).thenReturn(Collections.emptyMap());

        PreconditionValidator validatorZero = new PreconditionValidator(icZero, caZero);
        PreconditionValidator returnedZero = validatorZero.validateZeroAttributes();

        // the method should return the same validator instance
        assertSame(validatorZero, returnedZero);
        // no error should be reported
        Mockito.verify(caZero, Mockito.never()).addError(anyString());

        // ----------- Scenario 2: element has one or more attributes -----------
        SaxEventInterpretationContext icNonZero = Mockito.mock(SaxEventInterpretationContext.class);
        ContextAware caNonZero = Mockito.mock(ContextAware.class);
        Map<String, String> attrs = new HashMap<>();
        attrs.put("someAttribute", "someValue");
        Mockito.when(icNonZero.getAttributeMap()).thenReturn(attrs);

        PreconditionValidator validatorNonZero = new PreconditionValidator(icNonZero, caNonZero);
        PreconditionValidator returnedNonZero = validatorNonZero.validateZeroAttributes();

        // the method should still return the same validator instance
        assertSame(validatorNonZero, returnedNonZero);
        // an error must be reported because attributes are present
        Mockito.verify(caNonZero, Mockito.times(1)).addError(anyString());
    }
}
