package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

/**
 * Tests for {@link PreconditionValidator#isInvalidAttribute(String)}.
 */
public class PreconditionValidator_isInvalidAttribute_6_SBTest {

    @Test
    public void testIsInvalidAttribute() {
        // Arrange – create the collaborators required by the constructor
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext mockInterpretationContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Stub attribute values
        Mockito.when(mockAttributes.getValue("nullAttr")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("emptyAttr")).thenReturn("");
        Mockito.when(mockAttributes.getValue("spaceAttr")).thenReturn("   ");
        Mockito.when(mockAttributes.getValue("validAttr")).thenReturn("someValue");

        // The element name is not used by the method under test, any non‑null string works
        String elementName = "testElement";

        // Create the validator with the mocked collaborators
        PreconditionValidator validator = new PreconditionValidator(
                mockContextAware,
                mockInterpretationContext,
                elementName,
                mockAttributes
        );

        // Act & Assert
        // Null value should be considered invalid
        assertTrue("Attribute with null value must be invalid",
                validator.isInvalidAttribute("nullAttr"));

        // Empty string should be considered invalid
        assertTrue("Attribute with empty string must be invalid",
                validator.isInvalidAttribute("emptyAttr"));

        // String consisting only of spaces should be considered invalid
        assertTrue("Attribute with only spaces must be invalid",
                validator.isInvalidAttribute("spaceAttr"));

        // Non‑empty, non‑space value should be considered valid
        assertFalse("Attribute with a proper value must be valid",
                validator.isInvalidAttribute("validAttr"));
    }
}
