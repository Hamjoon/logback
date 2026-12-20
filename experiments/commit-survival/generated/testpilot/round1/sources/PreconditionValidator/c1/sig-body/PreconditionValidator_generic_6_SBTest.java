package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PreconditionValidator_generic_6_SBTest {

    @Test
    public void testGeneric() throws Exception {
        // ---------- scenario 1 : missing attribute ----------
        // mock the SAX Attributes to return null for the requested attribute
        Attributes missingAttr = Mockito.mock(Attributes.class);
        Mockito.when(missingAttr.getValue("myAttr")).thenReturn(null);

        // mock the interpretation context to return a deterministic line number
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctx.getLineNumber()).thenReturn(42);

        // create a validator that captures the error message
        PreconditionValidator validatorMissing = new PreconditionValidator() {
            String capturedError;

            @Override
            public void addError(String msg) {
                this.capturedError = msg;
                super.addError(msg);
            }
        };

        // inject the mocked fields via reflection
        Field attrField = PreconditionValidator.class.getDeclaredField("attributes");
        attrField.setAccessible(true);
        attrField.set(validatorMissing, missingAttr);

        Field tagField = PreconditionValidator.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        tagField.set(validatorMissing, "testTag");

        Field ctxField = PreconditionValidator.class.getDeclaredField("intercon");
        ctxField.setAccessible(true);
        ctxField.set(validatorMissing, ctx);

        // invoke the method under test
        validatorMissing.generic("myAttr");

        // verify that the validator is marked invalid
        Field validField = PreconditionValidator.class.getDeclaredField("valid");
        validField.setAccessible(true);
        boolean valid = (boolean) validField.get(validatorMissing);
        assertFalse("Validator should be invalid when attribute is missing", valid);

        // verify that an appropriate error message was recorded
        String errorMsg = (String) validatorMissing.getClass()
                .getDeclaredField("capturedError")
                .get(validatorMissing);
        assertNotNull("Error message should be captured", errorMsg);
        assertTrue("Error message should mention missing attribute",
                errorMsg.contains("Missing attribute [myAttr]"));
        assertTrue("Error message should contain element name",
                errorMsg.contains("element [testTag]"));
        assertTrue("Error message should contain line number",
                errorMsg.contains("line 42"));

        // ---------- scenario 2 : attribute present ----------
        // mock the SAX Attributes to return a non‑empty value
        Attributes presentAttr = Mockito.mock(Attributes.class);
        Mockito.when(presentAttr.getValue("myAttr")).thenReturn("someValue");

        // reuse the same context (line number does not matter here)
        PreconditionValidator validatorPresent = new PreconditionValidator() {
            String capturedError;

            @Override
            public void addError(String msg) {
                this.capturedError = msg;
                super.addError(msg);
            }
        };

        // inject fields
        attrField.set(validatorPresent, presentAttr);
        tagField.set(validatorPresent, "testTag");
        ctxField.set(validatorPresent, ctx);

        // invoke the method under test
        validatorPresent.generic("myAttr");

        // validator should remain valid
        boolean stillValid = (boolean) validField.get(validatorPresent);
        assertTrue("Validator should stay valid when attribute is present", stillValid);

        // no error should have been recorded
        String noError = (String) validatorPresent.getClass()
                .getDeclaredField("capturedError")
                .get(validatorPresent);
        assertNull("No error should be recorded when attribute is present", noError);
    }
}
