package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PreconditionValidator_validateZeroAttributes_1_STest {

    @Test
    public void testValidateZeroAttributes() {
        // -----------------------------------------------------------------
        // Arrange – a mock ContextAware to capture error messages
        // -----------------------------------------------------------------
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        PreconditionValidator validator = new PreconditionValidator(mockContextAware);

        // -----------------------------------------------------------------
        // Arrange – a mock SaxEventInterpretationContext that will return
        // an empty attribute map (zero‑attributes case)
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ic.getAttributeMap()).thenReturn(new HashMap<String, String>());

        // -----------------------------------------------------------------
        // Act – validate with zero attributes
        // -----------------------------------------------------------------
        validator.setInterpretationContext(ic);
        PreconditionValidator returned = validator.validateZeroAttributes();

        // -----------------------------------------------------------------
        // Assert – the same validator instance is returned and no error is
        // reported to the ContextAware
        // -----------------------------------------------------------------
        assertSame("validateZeroAttributes should return the same validator instance",
                validator, returned);
        Mockito.verify(mockContextAware, Mockito.never())
                .addError(Mockito.anyString());

        // -----------------------------------------------------------------
        // Arrange – now simulate a non‑empty attribute map
        // -----------------------------------------------------------------
        Map<String, String> nonEmptyAttrs = new HashMap<>();
        nonEmptyAttrs.put("someAttribute", "someValue");
        Mockito.when(ic.getAttributeMap()).thenReturn(nonEmptyAttrs);

        // -----------------------------------------------------------------
        // Act – validate with a non‑empty attribute map
        // -----------------------------------------------------------------
        validator.validateZeroAttributes();

        // -----------------------------------------------------------------
        // Assert – an error should have been reported.  The exact message is
        // implementation‑specific, but it must contain the word "attribute".
        // -----------------------------------------------------------------
        Mockito.verify(mockContextAware, Mockito.atLeastOnce())
                .addError(Mockito.argThat(msg -> msg != null && msg.toLowerCase().contains("attribute")));
    }
}
