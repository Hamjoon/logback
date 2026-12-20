package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class PreconditionValidator_validateValueAttribute_4_STest {

    @Test
    public void testValidateValueAttribute() {
        // -----------------------------------------------------------------
        // 1) Happy‑path: a non‑empty value attribute should be accepted and the
        //    same validator instance should be returned.
        // -----------------------------------------------------------------
        PreconditionValidator validator = new PreconditionValidator();

        // The validator needs a Context (it extends ContextAwareBase).  A simple
        // ContextBase is sufficient for the test.
        validator.setContext(new ContextBase());

        // The value attribute is set via the public setter that the Joran
        // framework uses when parsing XML.
        validator.setValue("someNonEmptyValue");

        // The method under test should return the validator itself (i.e. a
        // non‑null reference) when the value attribute is valid.
        PreconditionValidator happyResult = validator.validateValueAttribute();
        assertNotNull("Validator should return a non‑null instance for a valid value", happyResult);
        assertSame("Returned instance should be the original validator", validator, happyResult);

        // -----------------------------------------------------------------
        // 2) Error‑path: a missing (null or empty) value attribute should be
        //    rejected and the method should return null.
        // -----------------------------------------------------------------
        validator.setValue(null); // simulate missing attribute
        PreconditionValidator nullResult = validator.validateValueAttribute();
        assertNull("Validator should return null when the value attribute is missing", nullResult);

        // Also verify that an empty string is treated the same way.
        validator.setValue("");
        PreconditionValidator emptyResult = validator.validateValueAttribute();
        assertNull("Validator should return null when the value attribute is empty", emptyResult);
    }
}
