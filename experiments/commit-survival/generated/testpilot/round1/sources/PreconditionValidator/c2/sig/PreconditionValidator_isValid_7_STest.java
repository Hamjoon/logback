package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class PreconditionValidator_isValid_7_STest {

    @Test
    public void testIsValid() throws Exception {
        // Arrange – create a validator with a dummy context and interpretation context
        PreconditionValidator validator = new PreconditionValidator();
        validator.setContext(new ContextAwareBase() {});
        validator.setInterpretationContext(Mockito.mock(SaxEventInterpretationContext.class));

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
