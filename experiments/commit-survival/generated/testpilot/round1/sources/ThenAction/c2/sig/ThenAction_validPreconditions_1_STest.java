package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ThenAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        ThenAction thenAction = new ThenAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String elementName = "then";

        // Act & Assert – case where preconditions are satisfied (static validator returns true)
        try (MockedStatic<PreconditionValidator> mockedValidator = Mockito.mockStatic(PreconditionValidator.class)) {
            mockedValidator
                .when(() -> PreconditionValidator.validatePreconditions(ctx, elementName, attrs))
                .thenReturn(true);

            boolean result = thenAction.validPreconditions(ctx, elementName, attrs);
            assertTrue("validPreconditions should return true when validator returns true", result);

            // Verify that the static method was invoked exactly once with the expected arguments
            mockedValidator.verify(() -> PreconditionValidator.validatePreconditions(ctx, elementName, attrs));
        }

        // Act & Assert – case where preconditions are NOT satisfied (static validator returns false)
        try (MockedStatic<PreconditionValidator> mockedValidator = Mockito.mockStatic(PreconditionValidator.class)) {
            mockedValidator
                .when(() -> PreconditionValidator.validatePreconditions(ctx, elementName, attrs))
                .thenReturn(false);

            boolean result = thenAction.validPreconditions(ctx, elementName, attrs);
            assertFalse("validPreconditions should return false when validator returns false", result);

            // Verify that the static method was invoked exactly once with the expected arguments
            mockedValidator.verify(() -> PreconditionValidator.validatePreconditions(ctx, elementName, attrs));
        }
    }
}
