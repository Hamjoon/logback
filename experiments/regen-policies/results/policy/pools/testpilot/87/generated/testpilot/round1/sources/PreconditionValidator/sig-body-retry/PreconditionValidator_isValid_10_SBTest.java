package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PreconditionValidator_isValid_10_SBTest {

    @Test
    public void testIsValid() throws Exception {
        // --------------------------------------------------------------------
        // Build a proper PreconditionValidator instance.
        // --------------------------------------------------------------------
        // ContextAware – we can use an anonymous subclass of ContextAwareBase,
        // which already implements all required methods.
        ContextAware contextAware = new ContextAwareBase() {};

        // SaxEventInterpretationContext – default constructor is sufficient.
        SaxEventInterpretationContext saxContext = new SaxEventInterpretationContext();

        // The name argument is not used by the validator logic, any non‑null
        // string works.
        String elementName = "testElement";

        // Empty Attributes implementation.
        Attributes attributes = new AttributesImpl();

        // Create the validator with the required constructor.
        PreconditionValidator validator = new PreconditionValidator(
                contextAware,
                saxContext,
                elementName,
                attributes
        );

        // By default the validator should be in a valid state.
        assertTrue("Validator should be valid by default", validator.isValid());

        // --------------------------------------------------------------------
        // Manipulate the private 'valid' flag via reflection.
        // --------------------------------------------------------------------
        Field validField = PreconditionValidator.class.getDeclaredField("valid");
        validField.setAccessible(true);
        validField.setBoolean(validator, false);

        // The isValid() method must now report false.
        assertFalse("Validator should report invalid after flag is set to false", validator.isValid());

        // Restore the flag to true and verify again.
        validField.setBoolean(validator, true);
        assertTrue("Validator should report valid after flag is set back to true", validator.isValid());
    }
}
