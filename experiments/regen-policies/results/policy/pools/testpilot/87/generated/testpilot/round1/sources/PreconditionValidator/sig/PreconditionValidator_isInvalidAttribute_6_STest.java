package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class PreconditionValidator_isInvalidAttribute_6_STest {

    @Test
    public void testIsInvalidAttribute() {
        // Arrange
        PreconditionValidator validator = new PreconditionValidator();

        // Act & Assert
        // The only valid attribute for a pre‑condition is the constant defined in JoranConstants.
        assertFalse("The attribute 'condition' should be considered valid",
                validator.isInvalidAttribute(JoranConstants.CONDITION_ATTR));

        // Any other attribute name must be reported as invalid.
        assertTrue("An unknown attribute should be considered invalid",
                validator.isInvalidAttribute("unknownAttribute"));

        // Null attribute names are treated as not invalid (no error should be raised).
        assertFalse("A null attribute name should not be considered invalid",
                validator.isInvalidAttribute(null));
    }
}
