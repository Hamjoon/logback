package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PreconditionValidator_isInvalidAttribute_6_STest {

    @Test
    public void testIsInvalidAttribute() {
        // Arrange: create the required collaborators using Mockito
        ContextAware contextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext interpretationContext = Mockito.mock(SaxEventInterpretationContext.class);
        String elementName = "precondition";
        Attributes attributes = Mockito.mock(Attributes.class);

        // The constructor of PreconditionValidator requires the four arguments above
        PreconditionValidator validator = new PreconditionValidator(
                contextAware,
                interpretationContext,
                elementName,
                attributes
        );

        // Act & Assert
        // The only valid attribute for a pre‑condition is the literal "condition"
        assertFalse("The attribute 'condition' should be considered valid",
                validator.isInvalidAttribute("condition"));

        // Any other attribute name must be reported as invalid.
        assertTrue("An unknown attribute should be considered invalid",
                validator.isInvalidAttribute("unknownAttribute"));

        // Null attribute names are treated as not invalid (no error should be raised).
        assertFalse("A null attribute name should not be considered invalid",
                validator.isInvalidAttribute(null));
    }
}
