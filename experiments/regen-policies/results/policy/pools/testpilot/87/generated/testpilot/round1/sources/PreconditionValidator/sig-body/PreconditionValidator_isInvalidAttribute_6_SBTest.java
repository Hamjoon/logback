package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PreconditionValidator_isInvalidAttribute_6_SBTest {

    @Test
    public void testIsInvalidAttribute() {
        // Arrange – create a mock Attributes instance and stub its getValue method
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Mockito.when(mockAttributes.getValue("missing")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("empty")).thenReturn("");
        Mockito.when(mockAttributes.getValue("spaces")).thenReturn("   ");
        Mockito.when(mockAttributes.getValue("valid")).thenReturn("someValue");

        // Create the validator and inject the mocked Attributes
        PreconditionValidator validator = new PreconditionValidator();
        validator.setAttributes(mockAttributes);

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
