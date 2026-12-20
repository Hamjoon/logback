package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextAware;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class PreconditionValidator_isInvalidAttribute_6_SBTest {

    @Test
    public void testIsInvalidAttribute() {
        // Arrange – mock the collaborators required by the constructor
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext mockInterpretationContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Stub the attribute values that the validator will inspect
        Mockito.when(mockAttributes.getValue("missing")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("empty")).thenReturn("");
        Mockito.when(mockAttributes.getValue("spaces")).thenReturn("   ");
        Mockito.when(mockAttributes.getValue("valid")).thenReturn("someValue");

        // Create the validator with the mocked dependencies
        PreconditionValidator validator = new PreconditionValidator(
                mockContextAware,
                mockInterpretationContext,
                "testElement",
                mockAttributes
        );

        // Act & Assert – verify the method returns true for null/empty/blank values
        assertTrue("Attribute 'missing' should be considered invalid (null)",
                validator.isInvalidAttribute("missing"));
        assertTrue("Attribute 'empty' should be considered invalid (empty string)",
                validator.isInvalidAttribute("empty"));
        assertTrue("Attribute 'spaces' should be considered invalid (all spaces)",
                validator.isInvalidAttribute("spaces"));

        // Verify that a non‑empty, non‑blank value is considered valid
        assertFalse("Attribute 'valid' should be considered valid (non‑empty)",
                validator.isInvalidAttribute("valid"));
    }
}
