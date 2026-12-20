package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests the {@link PreconditionValidator#validateClassAttribute()} method.
 *
 * The method is a thin delegator to {@code validateGivenAttribute(Action.CLASS_ATTRIBUTE)}.
 * This test verifies that delegation occurs with the correct constant and that the
 * returned instance is the same as the original validator.
 */
public class PreconditionValidator_validateClassAttribute_2_SBTest {

    @Test
    public void testValidateClassAttribute() {
        // -----------------------------------------------------------------
        // Arrange: create the minimal context objects required by the validator.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        ContextAware contextAware = new ContextAwareBase() {
            // No additional behaviour needed for the test.
        };

        // Mock the Attributes object that the validator expects.
        Attributes attrs = Mockito.mock(Attributes.class);
        // The validator will ask for the value of Action.CLASS_ATTRIBUTE.
        when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("java.lang.String");

        // Build a real validator instance with the correct constructor signature.
        PreconditionValidator realValidator = new PreconditionValidator(
                contextAware,
                ic,
                "someElement",
                attrs
        );

        // Spy on the real instance so we can verify the internal delegation.
        PreconditionValidator spyValidator = Mockito.spy(realValidator);

        // -----------------------------------------------------------------
        // Act: invoke the method under test.
        // -----------------------------------------------------------------
        PreconditionValidator returned = spyValidator.validateClassAttribute();

        // -----------------------------------------------------------------
        // Assert: verify delegation and return value.
        // -----------------------------------------------------------------
        // The validator should have called validateGivenAttribute with the
        // Action.CLASS_ATTRIBUTE constant.
        verify(spyValidator).validateGivenAttribute(Action.CLASS_ATTRIBUTE);

        // The method should return the same validator instance (the usual
        // fluent‑API contract of PreconditionValidator).
        assertSame("validateClassAttribute should return the same instance", spyValidator, returned);
    }
}
