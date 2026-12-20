package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class PreconditionValidator_validateNameAttribute_3_SBTest {

    @Test
    public void testValidateNameAttribute() {
        // -------------------------------------------------
        // Scenario 1: the "name" attribute is present and non‑empty
        // -------------------------------------------------
        // Mock the collaborators required by PreconditionValidator
        ContextAware contextAwarePresent = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext icPresent = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrsPresent = Mockito.mock(Attributes.class);
        // The validator looks for the attribute named "name"
        Mockito.when(attrsPresent.getValue("name")).thenReturn("myName");

        // Create the validator with the mocked dependencies
        PreconditionValidator validatorPresent = new PreconditionValidator(
                contextAwarePresent,
                icPresent,
                "someTag",
                attrsPresent
        );

        // Invoke the method under test
        PreconditionValidator resultPresent = validatorPresent.validateNameAttribute();

        // Verify the expected behaviour
        assertNotNull("Validator should return itself when the name attribute is present", resultPresent);
        assertSame("Returned instance should be the same validator", validatorPresent, resultPresent);

        // -------------------------------------------------
        // Scenario 2: the "name" attribute is missing (null)
        // -------------------------------------------------
        ContextAware contextAwareMissing = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext icMissing = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrsMissing = Mockito.mock(Attributes.class);
        // Simulate a missing "name" attribute
        Mockito.when(attrsMissing.getValue("name")).thenReturn(null);

        PreconditionValidator validatorMissing = new PreconditionValidator(
                contextAwareMissing,
                icMissing,
                "someTag",
                attrsMissing
        );

        PreconditionValidator resultMissing = validatorMissing.validateNameAttribute();

        // When the attribute is missing the validator should return null
        assertNull("Validator should return null when the name attribute is missing", resultMissing);
    }
}
