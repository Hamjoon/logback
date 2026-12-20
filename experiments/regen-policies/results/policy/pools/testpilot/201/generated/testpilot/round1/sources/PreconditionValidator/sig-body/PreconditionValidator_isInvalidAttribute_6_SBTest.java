package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Tests for {@link PreconditionValidator#isInvalidAttribute(String)}.
 */
public class PreconditionValidator_isInvalidAttribute_6_SBTest {

    @Test
    public void testIsInvalidAttribute() {
        // Arrange
        PreconditionValidator validator = new PreconditionValidator();

        // Mock the SAX Attributes object
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        validator.setAttributes(mockAttributes);

        // Define attribute values for the test cases
        Mockito.when(mockAttributes.getValue("nullAttr")).thenReturn(null);
        Mockito.when(mockAttributes.getValue("emptyAttr")).thenReturn("");
        Mockito.when(mockAttributes.getValue("spaceAttr")).thenReturn("   ");
        Mockito.when(mockAttributes.getValue("validAttr")).thenReturn("someValue");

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
