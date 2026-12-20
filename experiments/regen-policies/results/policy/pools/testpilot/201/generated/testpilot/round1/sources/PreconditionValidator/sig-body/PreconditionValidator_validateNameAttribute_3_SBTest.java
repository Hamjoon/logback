package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link PreconditionValidator#validateNameAttribute()}.
 */
public class PreconditionValidator_validateNameAttribute_3_SBTest {

    @Test
    public void testValidateNameAttribute() throws Exception {
        // -----------------------------------------------------------------
        // 1) Happy path – the required "name" attribute is present.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();
        InterpretationContext ic = new InterpretationContext(context);
        SaxEventInterpretationContext saxIc = new SaxEventInterpretationContext(ic);
        // the attribute that the validator checks
        saxIc.addAttribute("name", "myLogger");

        PreconditionValidator validator = new PreconditionValidator();
        validator.setContext(context);
        // inject the SaxEventInterpretationContext (field name is "ic")
        Field icField = PreconditionValidator.class.getDeclaredField("ic");
        icField.setAccessible(true);
        icField.set(validator, saxIc);

        // invoke the method under test
        validator.validateNameAttribute();

        // No error should have been recorded
        assertEquals("When the name attribute is present no error must be added",
                0, validator.getErrorCount());

        // -----------------------------------------------------------------
        // 2) Error path – the required "name" attribute is missing.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext saxIcMissing = new SaxEventInterpretationContext(ic);
        // (do NOT add a "name" attribute)

        // reuse the same validator instance, reset its error state
        validator.clearAllErrors();
        icField.set(validator, saxIcMissing);

        // invoke the method again – this time the attribute is absent
        validator.validateNameAttribute();

        // An error must have been recorded
        assertEquals("When the name attribute is missing exactly one error must be added",
                1, validator.getErrorCount());

        // The error message should mention the missing attribute name
        String errorMsg = validator.getErrorList().get(0);
        assertTrue("Error message should contain the missing attribute name",
                errorMsg.contains("name"));
    }
}
