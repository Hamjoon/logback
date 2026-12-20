package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.PreconditionValidator;   // corrected import
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ThenAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() throws Exception {
        // Mock the interpretation context and the XML attributes
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Instance of the class under test
        ThenAction action = new ThenAction();

        // Obtain a reference to the protected method via reflection
        Method validPreconditionsMethod = ThenAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        validPreconditionsMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // Scenario 1: PreconditionValidator.validatePreconditions returns true
        // -----------------------------------------------------------------
        try (org.mockito.MockedStatic<PreconditionValidator> mockedValidator = Mockito.mockStatic(PreconditionValidator.class)) {
            mockedValidator
                    .when(() -> PreconditionValidator.validatePreconditions(ctx, "testName", attrs))
                    .thenReturn(true);

            boolean resultTrue = (Boolean) validPreconditionsMethod.invoke(action, ctx, "testName", attrs);
            assertTrue("validPreconditions should return true when the validator returns true", resultTrue);
        }

        // -----------------------------------------------------------------
        // Scenario 2: PreconditionValidator.validatePreconditions returns false
        // -----------------------------------------------------------------
        try (org.mockito.MockedStatic<PreconditionValidator> mockedValidator = Mockito.mockStatic(PreconditionValidator.class)) {
            mockedValidator
                    .when(() -> PreconditionValidator.validatePreconditions(ctx, "testName", attrs))
                    .thenReturn(false);

            boolean resultFalse = (Boolean) validPreconditionsMethod.invoke(action, ctx, "testName", attrs);
            assertFalse("validPreconditions should return false when the validator returns false", resultFalse);
        }
    }
}
