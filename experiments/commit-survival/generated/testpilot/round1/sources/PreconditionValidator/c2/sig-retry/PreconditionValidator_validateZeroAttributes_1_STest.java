package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class PreconditionValidator_validateZeroAttributes_1_STest {

    @Test
    public void testValidateZeroAttributes() {
        // -----------------------------------------------------------------
        // Arrange – a mock ContextAware to capture error messages
        // -----------------------------------------------------------------
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext mockInterpretationContext = Mockito.mock(SaxEventInterpretationContext.class);
        String tagName = "testTag";

        // -----------------------------------------------------------------
        // Arrange – a mock Attributes that reports zero attributes
        // -----------------------------------------------------------------
        Attributes zeroAttrs = Mockito.mock(Attributes.class);
        Mockito.when(zeroAttrs.getLength()).thenReturn(0);

        // -----------------------------------------------------------------
        // Act – validate with zero attributes
        // -----------------------------------------------------------------
        PreconditionValidator validatorZero = new PreconditionValidator(
                mockContextAware,
                mockInterpretationContext,
                tagName,
                zeroAttrs);

        PreconditionValidator returnedZero = validatorZero.validateZeroAttributes();

        // -----------------------------------------------------------------
        // Assert – the same validator instance is returned and no error is
        // reported to the ContextAware
        // -----------------------------------------------------------------
        assertSame("validateZeroAttributes should return the same validator instance",
                validatorZero, returnedZero);
        Mockito.verify(mockContextAware, Mockito.never())
                .addError(Mockito.anyString());

        // -----------------------------------------------------------------
        // Arrange – a mock Attributes that reports a non‑empty attribute map
        // -----------------------------------------------------------------
        Attributes nonEmptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(nonEmptyAttrs.getLength()).thenReturn(1);
        // Provide a name for the first attribute so that the validator can
        // include it in the error message (implementation‑specific).
        Mockito.when(nonEmptyAttrs.getLocalName(0)).thenReturn("someAttribute");
        Mockito.when(nonEmptyAttrs.getQName(0)).thenReturn("someAttribute");
        Mockito.when(nonEmptyAttrs.getValue(0)).thenReturn("someValue");

        // -----------------------------------------------------------------
        // Act – validate with a non‑empty attribute map
        // -----------------------------------------------------------------
        PreconditionValidator validatorNonEmpty = new PreconditionValidator(
                mockContextAware,
                mockInterpretationContext,
                tagName,
                nonEmptyAttrs);

        validatorNonEmpty.validateZeroAttributes();

        // -----------------------------------------------------------------
        // Assert – an error should have been reported.  The exact message is
        // implementation‑specific, but it must contain the word "attribute".
        // -----------------------------------------------------------------
        Mockito.verify(mockContextAware, Mockito.atLeastOnce())
                .addError(Mockito.argThat(msg ->
                        msg != null && msg.toLowerCase().contains("attribute")));
    }
}
