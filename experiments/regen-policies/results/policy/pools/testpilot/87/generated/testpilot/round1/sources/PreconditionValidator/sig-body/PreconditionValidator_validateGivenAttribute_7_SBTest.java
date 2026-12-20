package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link PreconditionValidator#validateGivenAttribute(String)}.
 */
public class PreconditionValidator_validateGivenAttribute_7_SBTest {

    @Test
    public void testValidateGivenAttribute() {
        // --------------------------------------------------------------------
        // Arrange – a mock interpretation context (the validator only needs it
        // for construction, we do not exercise its behaviour here).
        // --------------------------------------------------------------------
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);

        // --------------------------------------------------------------------
        // Case 1 – the attribute is considered invalid.
        // --------------------------------------------------------------------
        PreconditionValidator invalidValidator = Mockito.spy(
                new PreconditionValidator(mockContext, "element") {
                    @Override
                    protected boolean isInvalidAttribute(String attributeName) {
                        // Force the attribute to be invalid for this test case.
                        return true;
                    }
                });

        // Act
        invalidValidator.validateGivenAttribute("missingAttr");

        // Assert
        assertFalse("Validator should be marked as invalid when the attribute is invalid",
                invalidValidator.isValid());
        // Verify that the helper method that records the error is invoked.
        verify(invalidValidator, times(1)).addMissingAttributeError("missingAttr");

        // --------------------------------------------------------------------
        // Case 2 – the attribute is considered valid.
        // --------------------------------------------------------------------
        PreconditionValidator validValidator = Mockito.spy(
                new PreconditionValidator(mockContext, "element") {
                    @Override
                    protected boolean isInvalidAttribute(String attributeName) {
                        // Force the attribute to be valid for this test case.
                        return false;
                    }
                });

        // Act
        validValidator.validateGivenAttribute("presentAttr");

        // Assert
        assertTrue("Validator should remain valid when the attribute is valid",
                validValidator.isValid());
        // No error‑recording method should be called.
        verify(validValidator, never()).addMissingAttributeError(anyString());
    }
}
