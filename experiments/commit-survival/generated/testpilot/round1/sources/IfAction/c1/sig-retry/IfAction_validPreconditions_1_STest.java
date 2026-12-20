package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.Attributes;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class IfAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // Arrange: mock the context and the Joran Attributes
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        IfAction action = new IfAction();

        // ---- case 1: validator returns true ----
        try (MockedStatic<PreconditionValidator> mocked = Mockito.mockStatic(PreconditionValidator.class)) {
            mocked.when(() -> PreconditionValidator.validatePreconditions(ctx, "if", attrs))
                  .thenReturn(true);

            boolean result = action.validPreconditions(ctx, "if", attrs);
            assertTrue("validPreconditions should return true when PreconditionValidator returns true", result);
        }

        // ---- case 2: validator returns false ----
        try (MockedStatic<PreconditionValidator> mocked = Mockito.mockStatic(PreconditionValidator.class)) {
            mocked.when(() -> PreconditionValidator.validatePreconditions(ctx, "if", attrs))
                  .thenReturn(false);

            boolean result = action.validPreconditions(ctx, "if", attrs);
            assertFalse("validPreconditions should return false when PreconditionValidator returns false", result);
        }
    }
}
