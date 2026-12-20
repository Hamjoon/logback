package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.anyString;

/**
 * Fixed test for {@link PreconditionValidator#validateZeroAttributes()}.
 *
 * The original test used a non‑existent {@code getAttributeMap()} method on
 * {@link SaxEventInterpretationContext} and called a constructor that does not
 * exist.  The real {@code PreconditionValidator} expects an {@link Attributes}
 * instance (from SAX) together with the element name.  This version creates the
 * required mocks and verifies the behaviour for both the “no attributes” and
 * “some attributes” scenarios.
 */
public class PreconditionValidator_validateZeroAttributes_1_STest {

    @Test
    public void testValidateZeroAttributes() {
        // -----------------------------------------------------------------
        // Scenario 1: element has zero attributes
        // -----------------------------------------------------------------
        SaxEventInterpretationContext icZero = Mockito.mock(SaxEventInterpretationContext.class);
        ContextAware caZero = Mockito.mock(ContextAware.class);
        Attributes attrsZero = Mockito.mock(Attributes.class);
        // an empty attribute list → length == 0
        Mockito.when(attrsZero.getLength()).thenReturn(0);

        // constructor: (ContextAware, SaxEventInterpretationContext, String, Attributes)
        PreconditionValidator validatorZero = new PreconditionValidator(caZero, icZero, "elementZero", attrsZero);
        PreconditionValidator returnedZero = validatorZero.validateZeroAttributes();

        // the method should return the same validator instance
        assertSame(validatorZero, returnedZero);
        // no error should be reported
        Mockito.verify(caZero, Mockito.never()).addError(anyString());

        // -----------------------------------------------------------------
        // Scenario 2: element has one or more attributes
        // -----------------------------------------------------------------
        SaxEventInterpretationContext icNonZero = Mockito.mock(SaxEventInterpretationContext.class);
        ContextAware caNonZero = Mockito.mock(ContextAware.class);
        Attributes attrsNonZero = Mockito.mock(Attributes.class);
        // simulate a non‑empty attribute list → length > 0
        Mockito.when(attrsNonZero.getLength()).thenReturn(1);
        // optional: provide a name/value for the first attribute (not required for the test)
        Mockito.when(attrsNonZero.getLocalName(0)).thenReturn("someAttribute");
        Mockito.when(attrsNonZero.getValue(0)).thenReturn("someValue");

        PreconditionValidator validatorNonZero = new PreconditionValidator(caNonZero, icNonZero, "elementNonZero", attrsNonZero);
        PreconditionValidator returnedNonZero = validatorNonZero.validateZeroAttributes();

        // the method should still return the same validator instance
        assertSame(validatorNonZero, returnedNonZero);
        // an error must be reported because attributes are present
        Mockito.verify(caNonZero, Mockito.times(1)).addError(anyString());
    }
}
