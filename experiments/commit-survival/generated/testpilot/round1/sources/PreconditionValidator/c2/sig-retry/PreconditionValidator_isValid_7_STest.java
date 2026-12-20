package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class PreconditionValidator_isValid_7_STest {

    @Test
    public void testIsValid() throws Exception {
        // Arrange – create a validator with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpretationContext mockInterpretationContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // The initial condition value does not matter because we will overwrite it via reflection
        PreconditionValidator validator = new PreconditionValidator(
                mockContext,
                mockInterpretationContext,
                "initial",
                mockAttributes
        );

        // Use reflection to manipulate the private 'condition' field
        java.lang.reflect.Field conditionField = PreconditionValidator.class.getDeclaredField("condition");
        conditionField.setAccessible(true);

        // 1. condition = "true"  → should be valid
        conditionField.set(validator, "true");
        assertTrue("Validator should be valid when condition is \"true\"", validator.isValid());

        // 2. condition = "false" → should be invalid
        conditionField.set(validator, "false");
        assertFalse("Validator should be invalid when condition is \"false\"", validator.isValid());

        // 3. condition = "" (empty) → should be invalid
        conditionField.set(validator, "");
        assertFalse("Validator should be invalid when condition is empty", validator.isValid());

        // 4. condition = null → should be invalid
        conditionField.set(validator, null);
        assertFalse("Validator should be invalid when condition is null", validator.isValid());
    }
}
