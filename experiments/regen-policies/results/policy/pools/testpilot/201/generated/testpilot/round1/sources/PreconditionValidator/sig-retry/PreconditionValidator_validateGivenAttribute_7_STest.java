package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Tests for {@link PreconditionValidator#validateGivenAttribute(String)}.
 * The test verifies that the method returns the same validator instance,
 * does not report an error for a non‑empty attribute, and reports an error
 * when the attribute is {@code null} or empty.
 */
public class PreconditionValidator_validateGivenAttribute_7_STest {

    @Test
    public void testValidateGivenAttribute() {
        // Mock the dependencies required by PreconditionValidator's constructor
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext mockInterpretationContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String elementName = "testElement";

        // Create a spy so we can verify interactions with addError()
        PreconditionValidator validator = Mockito.spy(
                new PreconditionValidator(mockContextAware, mockInterpretationContext, elementName, mockAttributes));

        // 1. Non‑empty attribute: should return the same instance and not log an error
        PreconditionValidator resultNonEmpty = validator.validateGivenAttribute("someValue");
        assertSame("The validator should return itself for a valid attribute", validator, resultNonEmpty);
        Mockito.verify(validator, Mockito.never()).addError(Mockito.anyString());

        // 2. Null attribute: should return the same instance and log an error
        PreconditionValidator resultNull = validator.validateGivenAttribute(null);
        assertSame("The validator should return itself for a null attribute", validator, resultNull);
        Mockito.verify(validator, Mockito.atLeastOnce()).addError(Mockito.anyString());

        // 3. Empty attribute: also should log an error (reset interactions first)
        Mockito.clearInvocations(validator);
        PreconditionValidator resultEmpty = validator.validateGivenAttribute("");
        assertSame("The validator should return itself for an empty attribute", validator, resultEmpty);
        Mockito.verify(validator, Mockito.atLeastOnce()).addError(Mockito.anyString());
    }
}
