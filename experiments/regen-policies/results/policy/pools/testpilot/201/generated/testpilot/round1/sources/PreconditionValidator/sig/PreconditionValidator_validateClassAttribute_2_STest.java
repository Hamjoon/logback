package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link PreconditionValidator#validateClassAttribute()}.
 */
public class PreconditionValidator_validateClassAttribute_2_STest {

    @Test
    public void testValidateClassAttribute() throws Exception {
        // -------------------------------------------------
        // SUCCESS CASE – a loadable class name is supplied
        // -------------------------------------------------
        PreconditionValidator validatorSuccess = new PreconditionValidator();

        // mock the interpretation context to return a valid class name
        SaxEventInterpretationContext icSuccess = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(icSuccess.getAttribute(JoranConstants.ATT_CLASS)).thenReturn("java.lang.String");

        // inject the mocked context into the validator (the field is declared in ActionBase)
        Field icField = PreconditionValidator.class.getSuperclass().getDeclaredField("ic");
        icField.setAccessible(true);
        icField.set(validatorSuccess, icSuccess);

        // invoke the method under test – it should return the validator itself
        PreconditionValidator returned = validatorSuccess.validateClassAttribute();
        assertSame("validateClassAttribute should return the same validator instance on success",
                validatorSuccess, returned);

        // -------------------------------------------------
        // FAILURE CASE – an unknown class name is supplied
        // -------------------------------------------------
        PreconditionValidator validatorFail = new PreconditionValidator();

        // mock the interpretation context to return a non‑existent class name
        SaxEventInterpretationContext icFail = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(icFail.getAttribute(JoranConstants.ATT_CLASS)).thenReturn("non.existent.FooBar");

        // inject the mocked context into the second validator
        icField.set(validatorFail, icFail);

        // invoke and expect an IllegalStateException
        try {
            validatorFail.validateClassAttribute();
            fail("Expected IllegalStateException because the class cannot be loaded");
        } catch (IllegalStateException ex) {
            // verify that the exception message mentions the problematic class name
            assertThat(ex.getMessage(), containsString("non.existent.FooBar"));
        }
    }
}
